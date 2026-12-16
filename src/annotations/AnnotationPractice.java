package annotations;

import java.lang.annotation.*;
import java.lang.reflect.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@interface MyAnnotation {
    String description();
    int val();
}

@MyAnnotation(description = "Test description", val = 5)
class AnnotationPractice {
    static void main() throws NoSuchMethodException {
        AnnotationPractice ob = new AnnotationPractice();
        Class<?> c = ob.getClass();
        MyAnnotation a = c.getAnnotation(MyAnnotation.class);
        IO.println("Class Annotation: " + a.description() + " " + a.val());

        Method m = c.getDeclaredMethod("instance");
        MyAnnotation ma = m.getAnnotation(MyAnnotation.class);
        IO.println("Method Annotation: " + ma.description() + " " + ma.val());
    }

    @MyAnnotation(description = "Method named instance", val = 10)
    void instance() {

    }
}

