package social;

import java.util.HashSet;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

import java.util.Set;
import java.util.HashSet;

@Entity
class Person {
  @Id
  private String code;
  private String name;
  private String surname;

  @ManyToMany
  private Set<Person> friends = new HashSet<>();

  @ManyToMany(mappedBy = "members")
  private Set<Group> groups = new HashSet<>();

  public Set<Group> getGroups() {
    return groups;
  }

  public Set<Person> getFriends() {
    return friends;
  }

  public void addFriend(Person p) {
    friends.add(p);
  }

  public void removeFriend(Person p) {
    friends.remove(p);
  }

  public Person() {
    // default constructor is needed by JPA
  }

  Person(String code, String name, String surname) {
    this.code = code;
    this.name = name;
    this.surname = surname;
  }

  String getCode() {
    return code;
  }

  String getName() {
    return name;
  }

  String getSurname() {
    return surname;
  }

  //....
}
