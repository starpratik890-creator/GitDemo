package com.framework.utils;

import com.github.javafaker.Faker;

import java.util.Locale;

/**
 * TestDataUtil - Generates realistic random test data using JavaFaker.
 */
public class TestDataUtil {

    private static final Faker faker = new Faker(Locale.ENGLISH);

    private TestDataUtil() {}

    public static String randomFirstName()     { return faker.name().firstName(); }
    public static String randomLastName()      { return faker.name().lastName(); }
    public static String randomFullName()      { return faker.name().fullName(); }
    public static String randomEmail()         { return faker.internet().emailAddress(); }
    public static String randomPhone()         { return faker.phoneNumber().phoneNumber(); }
    public static String randomAddress()       { return faker.address().streetAddress(); }
    public static String randomCity()          { return faker.address().city(); }
    public static String randomZip()           { return faker.address().zipCode(); }
    public static String randomState()         { return faker.address().stateAbbr(); }
    public static String randomCompany()       { return faker.company().name(); }
    public static String randomUsername()      { return faker.name().username(); }
    public static String randomPassword()      { return faker.internet().password(8, 16, true, true, true); }
    public static String randomCreditCard()    { return faker.finance().creditCard(); }
    public static int    randomInt(int max)    { return faker.number().numberBetween(1, max); }
    public static String randomAlphanumeric(int len) { return faker.lorem().characters(len, true, true); }

    /** Generate a unique email with a timestamp suffix to avoid conflicts. */
    public static String uniqueEmail() {
        return faker.name().username() + "_" + System.currentTimeMillis() + "@test.com";
    }
}
