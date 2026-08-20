package model;

/**
 * Abstract base class representing any person in the election system.
 * Demonstrates ABSTRACTION and is the root of the inheritance hierarchy
 * for Voter and Candidate.
 */
public abstract class Person {
    protected String id;
    protected String name;
    protected int age;

    public Person(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    /**
     * Abstract method — every subclass must define how it displays itself.
     * This is the hook for POLYMORPHISM.
     */
    public abstract void displayInfo();
}
