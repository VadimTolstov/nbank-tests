package api;

import config.Config;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;

/** Определяет версии бэкенда, для которых действует контракт теста. */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@ExtendWith(APIVersion.Selection.class)
public @interface APIVersion {
    String[] versions() default {"with_validation_fix"};

    /** Отбирает сценарии до создания пользователей и счетов. */
    final class Selection implements ExecutionCondition {
        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
            String version = Config.getInstance().apiVersion();
            return context.getElement()
                .flatMap(element -> AnnotationSupport.findAnnotation(element, APIVersion.class))
                .filter(annotation -> !Arrays.asList(annotation.versions()).contains(version))
                .map(annotation -> ConditionEvaluationResult.disabled("Incompatible API version " + version))
                .orElseGet(() -> ConditionEvaluationResult.enabled(version));
        }
    }
}
