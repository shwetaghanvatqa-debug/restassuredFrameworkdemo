package Payload;
public class PayloadTest {
    public static String createBooking() {

        return """
        {
            "firstname": "Shweta",
            "lastname": "Automation",
            "total price": 1500,
            "deposit": true,
            "booking dates": {
                "checkin": "2026-12-01",
                "checkout": "2026-12-05"
            },
            "additional needs": "Breakfast"
        }
        """;
    }

    public static String updateBooking() {

        return """
        {
            "firstname": "ShwetaUpdated",
            "lastname": "Testing",
            "total price": 2000,
            "deposit": false,
            "booking dates": {
                "checkin": "2026-12-10",
                "checkout": "2026-12-15"
            },
            "additional needs": "Lunch"
        }
        """;
    }

    public static String partialUpdate()
    {

        return """
        {
            "firstname": "APIUpdated"
        }
        """;
    }
}


