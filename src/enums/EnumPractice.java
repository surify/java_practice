package enums;

public class EnumPractice {
    static void main() {
        HttpRequestStatus status = HttpRequestStatus.PENDING;
        System.out.printf("%s %s", status, status.ordinal());
    }
}

enum HttpRequestStatus {
    PENDING,
    FULFILLED,
    REJECTED
}