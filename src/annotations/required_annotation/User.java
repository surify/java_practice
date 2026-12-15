package annotations.required_annotation;

public class User {

    @Required
    private String name;

    @Required
    private String email;

    private String phone;

    public User(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
}
