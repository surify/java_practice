package annotations.required_annotation;

import java.util.List;

public class RequiredAnnotationExample {

    public static void main(String[] args) throws Exception {
        User user = new User("Surya", null, "");

        List<String> errors = Validator.validate(user);

        if (errors.isEmpty()) {
            System.out.println("Validation successful!");
        } else {
            System.out.println("Validation failed:");
            errors.forEach(System.out::println);
        }
    }
}
