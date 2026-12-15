package annotations;

class OldClass {
    @Deprecated
    public void oldMethod() {
        System.out.println("This method is deprecated.");
    }
}

public class DeprecatedExample {
    public static void main(String[] args) {
        OldClass obj = new OldClass();
        obj.oldMethod();
    }
}
