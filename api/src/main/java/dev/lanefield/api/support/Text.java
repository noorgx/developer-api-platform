package dev.lanefield.api.support;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * A required free-text field, matching the contract's text rules: length counted in Unicode code
 * points (as JSON Schema counts it, so an emoji is one character, not two), no control characters
 * (Postgres cannot store NUL), and not only spaces.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = Text.Check.class)
public @interface Text {
    int min() default 1;

    int max();

    String message() default "must be {min} to {max} characters, no control characters, not only spaces";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    final class Check implements ConstraintValidator<Text, String> {
        private int min;
        private int max;

        @Override
        public void initialize(Text a) {
            min = a.min();
            max = a.max();
        }

        @Override
        public boolean isValid(String s, ConstraintValidatorContext ctx) {
            if (s == null) return false;
            int n = s.codePointCount(0, s.length());
            if (n < min || n > max) return false;
            boolean visible = false;
            for (int i = 0; i < s.length(); ) {
                int cp = s.codePointAt(i);
                if (cp < 0x20 || cp == 0x7F) return false;
                if (cp != ' ') visible = true;
                i += Character.charCount(cp);
            }
            return visible;
        }
    }
}
