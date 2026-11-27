# Отчёт о последовательном и параллельном выполнении тестов

Дата замеров — 18.11.2026. Выполнены три полных запуска `mvn clean test` для каждого режима — 1, 2, 4, 6 и 10 потоков.

## Конфигурация параллельного запуска

JUnit Jupiter выполняет тестовые методы и классы параллельно. Штатная конфигурация задаёт фиксированный пул из 10 потоков. При замерах параметры переопределялись через `-D`. Для последовательных прогонов использовалось `junit.jupiter.execution.parallel.enabled=false`. В параллельных прогонах `fixed.parallelism` и `fixed.max-pool-size` получали одинаковое значение из таблицы замеров. [Полный файл junit-platform.properties](src/test/resources/junit-platform.properties)

```properties
junit.jupiter.extensions.autodetection.enabled=true
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=concurrent
junit.jupiter.execution.parallel.mode.classes.default=concurrent
junit.jupiter.execution.parallel.config.strategy=fixed
junit.jupiter.execution.parallel.config.fixed.parallelism=10
junit.jupiter.execution.parallel.config.fixed.max-pool-size=10
```

## Изоляция данных между потоками

`AuthContext` хранит токены в `ThreadLocal`. Каждый поток получает собственную карту `логин → токен`. `AuthExtension` вызывает `clear()` после каждой проверки, поэтому при повторном использовании потока следующий тест начнёт с пустой карты. [AuthContext.java](src/test/java/api/core/AuthContext.java) · [AuthExtension.java](src/test/java/jupiter/extension/AuthExtension.java)

```java
private static final ThreadLocal<Map<String, String>> TOKENS =
        ThreadLocal.withInitial(HashMap::new);

public static void clear() {
    TOKENS.remove();
}
```

`UserRegistry` хранит список созданных пользователей в `ThreadLocal`. После теста `UserExtension` удаляет зарегистрированных пользователей и очищает реестр в `finally`. `TestsMethodContextExtension` таким же способом привязывает контекст JUnit к потоку на время теста. [UserRegistry.java](src/test/java/jupiter/UserRegistry.java) · [UserExtension.java](src/test/java/jupiter/extension/UserExtension.java) · [TestsMethodContextExtension.java](src/test/java/jupiter/extension/TestsMethodContextExtension.java)

## Замер длительности тестов

`TimingExtension` записывает `System.nanoTime()` перед выполнением тела теста. После выполнения расширение извлекает и удаляет время старта из `ExtensionContext.Store` этого запуска теста. Поэтому одновременные вызовы, в том числе отдельные случаи параметризованного теста, хранят замеры раздельно. JUnit автоматически подключает расширение через файл регистрации. [TimingExtension.java](src/test/java/jupiter/extension/TimingExtension.java) · [Файл регистрации расширений JUnit](src/test/resources/META-INF/services/org.junit.jupiter.api.extension.Extension)

```java
context.getStore(namespace).put("start", System.nanoTime());
```

Длительность тела теста выводится в строке `Test finished …, test duration … ms`. Таблица ниже использует длительности фаз из Maven Build Time Profiler. «Старт приложения» складывается из фаз `clean`, `process-resources`, `compile`, `process-test-resources` и `test-compile`. «Прогон тестов» соответствует фазе `test` с подготовкой и очисткой тестовых данных. Общее время равно сумме этих двух значений. Таблица сохраняет замеры от 18.11.2026. Хранение времени старта в `ExtensionContext.Store` добавлено после замеров по итогам проверки реализации.

## Все замеры, секунды

| Потоки | Прогон | Старт приложения | Прогон тестов | Общее время |
|---:|---:|---:|---:|---:|
| 1 | 1 | 2,856 | 57,430 | 60,286 |
| 1 | 2 | 2,781 | 57,232 | 60,013 |
| 1 | 3 | 3,098 | 58,241 | 61,339 |
| 2 | 1 | 2,840 | 32,038 | 34,878 |
| 2 | 2 | 3,061 | 33,028 | 36,089 |
| 2 | 3 | 2,830 | 31,508 | 34,338 |
| 4 | 1 | 2,850 | 20,943 | 23,793 |
| 4 | 2 | 2,896 | 21,103 | 23,999 |
| 4 | 3 | 2,818 | 19,437 | 22,255 |
| 6 | 1 | 3,014 | 16,634 | 19,648 |
| 6 | 2 | 3,450 | 24,992 | 28,442 |
| 6 | 3 | 2,850 | 17,568 | 20,418 |
| 10 | 1 | 2,809 | 16,631 | 19,440 |
| 10 | 2 | 3,209 | 17,753 | 20,962 |
| 10 | 3 | 3,008 | 22,463 | 25,471 |

## Сравнение по медиане общего времени

| Конфигурация | Потоки | Старт приложения, с | Прогон тестов, с | Общее время, с | Ускорение |
|---|---:|---:|---:|---:|---:|
| Без параллелизации | 1 | 2,856 | 57,430 | 60,286 | 1,00× |
| С параллелизацией | 2 | 2,840 | 32,038 | 34,878 | 1,73× |
| С параллелизацией | 4 | 2,850 | 20,943 | 23,793 | 2,53× |
| С параллелизацией | 6 | 2,850 | 17,568 | 20,418 | 2,95× |
| С параллелизацией | 10 | 3,209 | 17,753 | 20,962 | 2,88× |


## Выводы

1. По медиане общего времени лучший результат дали 6 потоков: 20,418 с против 60,286 с последовательно. Ускорение 2,95 раза, сокращение времени примерно на 66,1%.
2. Увеличение с 6 до 10 потоков не ускорило медианный запуск: 20,962 с, примерно на 2,7% дольше. Результаты близки. Вывод не абсолютный.
3. Подготовка до test занимает около 2,8–3,5 с и не получает существенной выгоды от параллельного выполнения JUnit. Основное ускорение приходится на фазу test.
4. После 6 потоков наблюдается плато; число одновременно работающих браузеров ограничено Selenoid, уперлись в лимит. Часть потоков может заниматься API-тестами, поэтому число потоков JUnit не равно числу активных браузеров.

