package dev.varsha.quote.support;

/** Request bodies shared by the API tests. */
public final class QuoteRequests {

    private QuoteRequests() {
    }

    public static String validQuote() {
        return quote("Anna", "Rossi", "anna.rossi@example.com", "1990-05-10", "AB123CD", "20000.00", "0");
    }

    public static String quote(String firstName, String lastName, String email, String birthDate,
                               String registration, String vehicleValue, String claims) {
        return """
                {
                  "driver": {
                    "firstName": %s,
                    "lastName": %s,
                    "email": %s,
                    "birthDate": %s
                  },
                  "vehicle": {
                    "registration": %s,
                    "value": %s
                  },
                  "claimsLast5Years": %s
                }
                """.formatted(text(firstName), text(lastName), text(email), text(birthDate),
                text(registration), vehicleValue == null ? "null" : vehicleValue,
                claims == null ? "null" : claims);
    }

    private static String text(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
