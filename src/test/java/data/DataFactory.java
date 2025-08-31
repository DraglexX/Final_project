package data;

import java.util.UUID;

public class DataFactory {
    public static String uniqueEmail() { return "user_" + UUID.randomUUID().toString().substring(0, 8) + "@example.test"; }
    public static String password()    { return "P@ssw0rd!"; }
    public static String name()        { return "Test User"; }

    public static String adTitle()       { return "Тест объявление " + UUID.randomUUID().toString().substring(0, 6); }
    public static String adDescription() { return "Описание для автотеста"; }
    public static String adPrice()       { return "1000"; }
    public static String category()      { return "Книги"; }
}
