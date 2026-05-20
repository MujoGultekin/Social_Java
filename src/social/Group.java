package social;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "social_group")
public class Group {
    @Id
    private String name;

    @ManyToMany
    private Set<Person> members = new HashSet<>();

    public Group() {}

    public Group(String name) {
        this.name = name;
        this.members = new HashSet<>();
    }

    public String getName() {
        return name;
    }

    public Set<Person> getMembers() {
        return members;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public void addMember(Person p) {
        members.add(p);
    }

    public void setMembers(Set<Person> people) {
        this.members = people;
    }
}

