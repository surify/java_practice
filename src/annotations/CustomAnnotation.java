package annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@interface MeasureTime {

}

public class CustomAnnotation {
    static void main() throws Exception {

    }
}

class MyApp {
    @MeasureTime
    void getUsers() throws InterruptedException {
        Thread.sleep(1000);
    }

    @MeasureTime
    void processPayment() throws InterruptedException {
        Thread.sleep(300);
    }
}