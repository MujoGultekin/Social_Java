package social;

import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

/**
 * Facade class for the social network system.
 * 
 */
public class Social {

  private final PersonRepository personRepository = new PersonRepository();
  private final GroupRepository groupRepository = new GroupRepository(JPAUtil.getEntityManager());
  private final PostRepository postRepository = new PostRepository(JPAUtil.getEntityManager());
  
  /**
   * Creates a new account for a person
   * 
   * @param code    nickname of the account
   * @param name    first name
   * @param surname last name
   * @throws PersonExistsException in case of duplicate code
   */
  public void addPerson(String code, String name, String surname) throws PersonExistsException {
    if (personRepository.findById(code).isPresent()){    // check if db already contains the code
        throw new PersonExistsException();
    }
    Person person = new Person(code, name, surname);    // create the person as a POJO
    personRepository.save(person);                      // save it to db
  }

  /**
   * Retrieves information about the person given their account code.
   * The info consists in name and surname of the person, in order, separated by
   * blanks.
   * 
   * @param code account code
   * @return the information of the person
   * @throws NoSuchCodeException if a person with that code does not exist
   */
  public String getPerson(String code) throws NoSuchCodeException {
    return personRepository.findById(code)
      .map(p -> p.getCode() + " " + p.getName() + " " + p.getSurname())
      .orElseThrow(NoSuchCodeException::new);
  }

  /**
   * Define a friendship relationship between two persons given their codes.
   * <p>
   * Friendship is bidirectional: if person A is adding as friend person B, that means
   * that person B automatically adds as friend person A.
   * 
   * @param codePerson1 first person code
   * @param codePerson2 second person code
   * @throws NoSuchCodeException in case either code does not exist
   */
  public void addFriendship(String codePerson1, String codePerson2) throws NoSuchCodeException {
    EntityManager em = JPAUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();

    try {
      tx.begin();
      Person p1 = em.find(Person.class, codePerson1);
      if (p1 == null) throw new NoSuchCodeException();

      Person p2 = em.find(Person.class, codePerson2);
      if (p2 == null) throw new NoSuchCodeException();

      p1.getFriends().add(p2);
      p2.getFriends().add(p1);

      tx.commit();
    } catch (RuntimeException ex) {
      if (tx.isActive()) tx.rollback();
      throw ex;
    } finally {
      em.close();
    }
  }
  

  /**
   * Retrieve the collection of their friends given the code of a person.
   *
   * @param codePerson code of the person
   * @return the list of person codes
   * @throws NoSuchCodeException in case the code does not exist
   */
  public Collection<String> listOfFriends(String codePerson) throws NoSuchCodeException {
    EntityManager em = JPAUtil.getEntityManager();
    try {
        Person person = em.find(Person.class, codePerson);
        if (person == null) throw new NoSuchCodeException();

        // Access friends inside the session
        person.getFriends().size();  // initialize lazy collection

        // Map to codes
        List<String> friendCodes = new ArrayList<>();
        for (Person friend : person.getFriends()) {
            friendCodes.add(friend.getCode());
        }
        Collections.sort(friendCodes);
        return friendCodes;
    } finally {
        em.close();
    }

  }

  /**
   * Creates a new group with the given name
   * 
   * @param groupName name of the group
   * @throws GroupExistsException if a group with given name does not exist
   */
  public void addGroup(String groupName) throws GroupExistsException {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();
    
    try {
        tx.begin();

        if (em.find(Group.class, groupName) != null) {
            throw new GroupExistsException();
        }

        Group group = new Group();
        group.setName(groupName);
        group.setMembers(new HashSet<>());

        em.persist(group);
        tx.commit();
    } catch (RuntimeException ex) {
        if (tx.isActive()) tx.rollback();
        throw ex;
    } finally {
        em.close();
    }
  }

  /**
   * Deletes the group with the given name
   * 
   * @param groupName name of the group
   * @throws NoSuchCodeException if a group with given name does not exist
   */
  public void deleteGroup(String groupName) throws NoSuchCodeException {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();

    try {
        tx.begin();

        Group group = em.find(Group.class, groupName);
        if (group == null) throw new NoSuchCodeException();

        em.remove(group);
        tx.commit();
    } catch (RuntimeException ex) {
        if (tx.isActive()) tx.rollback();
        throw ex;
    } finally {
        em.close();
    }

  }

  /**
   * Modifies the group name
   * 
   * @param groupName name of the group
   * @throws NoSuchCodeException if the original group name does not exist
   * @throws GroupExistsException if the target group name already exist
   */
  public void updateGroupName(String groupName, String newName) throws NoSuchCodeException, GroupExistsException {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();

    try {
        tx.begin();

        Group existing = em.find(Group.class, newName);
        if (existing != null) throw new GroupExistsException();

        Group group = em.find(Group.class, groupName);
        if (group == null) throw new NoSuchCodeException();

        // Yeni bir grup yaratıp kişileri taşıyabiliriz, çünkü isim primary key
        Group newGroup = new Group();
        newGroup.setName(newName);
        newGroup.setMembers(group.getMembers());

        em.persist(newGroup);
        em.remove(group);

        tx.commit();
    } catch (RuntimeException ex) {
        if (tx.isActive()) tx.rollback();
        throw ex;
    } finally {
        em.close();
    }
  }

  /**
   * Retrieves the list of groups.
   * 
   * @return the collection of group names
   */
  public Collection<String> listOfGroups() {
	// TO BE IMPLEMENTED
    EntityManager em = JPAUtil.getEntityManager();

    try {
        TypedQuery<String> query = em.createQuery("SELECT g.name FROM Group g", String.class);
        return query.getResultList();
    } finally {
        em.close();
    }
  }

  /**
   * Add a person to a group
   * 
   * @param codePerson person code
   * @param groupName  name of the group
   * @throws NoSuchCodeException in case the code or group name do not exist
   */
  public void addPersonToGroup(String codePerson, String groupName) throws NoSuchCodeException {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();

    try {
        tx.begin();

        Person person = em.find(Person.class, codePerson);
        Group group = em.find(Group.class, groupName);

        if (person == null || group == null) throw new NoSuchCodeException();

        group.getMembers().add(person);

        tx.commit();
    } catch (RuntimeException ex) {
        if (tx.isActive()) tx.rollback();
        throw ex;
    } finally {
        em.close();
    }
  }

  /**
   * Retrieves the list of people on a group
   * 
   * @param groupName name of the group
   * @return collection of person codes
   */
  public Collection<String> listOfPeopleInGroup(String groupName) {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();

    try {
        Group group = em.find(Group.class, groupName);
        if (group == null) return null;

        group.getMembers().size(); // Lazy init

        List<String> codes = new ArrayList<>();
        for (Person p : group.getMembers()) {
            codes.add(p.getCode());
        }

        Collections.sort(codes);
        return codes;
    } finally {
        em.close();
    }
  }

  /**
   * Retrieves the code of the person having the largest
   * group of friends
   * 
   * @return the code of the person
   */
  public String personWithLargestNumberOfFriends() {
	 // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    try {
        List<Person> people = em.createQuery("SELECT p FROM Person p", Person.class).getResultList();
        Person maxPerson = null;
        int maxFriends = -1;

        for (Person p : people) {
            // Lazy initialization (DB session açıkken)
            p.getFriends().size();
            if (p.getFriends().size() > maxFriends) {
                maxFriends = p.getFriends().size();
                maxPerson = p;
            }
        }
        return maxPerson != null ? maxPerson.getCode() : null;
    } finally {
        em.close();
    }
  }

  /**
   * Find the name of group with the largest number of members
   * 
   * @return the name of the group
   */
  public String largestGroup() {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    try {
        List<Group> groups = em.createQuery("SELECT g FROM Group g", Group.class).getResultList();
        Group maxGroup = null;
        int maxMembers = -1;

        for (Group g : groups) {
            // Lazy initialization (DB session açıkken)
            g.getMembers().size();
            if (g.getMembers().size() > maxMembers) {
                maxMembers = g.getMembers().size();
                maxGroup = g;
            }
        }
        return maxGroup != null ? maxGroup.getName() : null;
    } finally {
        em.close();
    }
  }

  /**
   * Find the code of the person that is member of
   * the largest number of groups
   * 
   * @return the code of the person
   */
  public String personInLargestNumberOfGroups() {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    try {
        List<Person> people = em.createQuery("SELECT p FROM Person p", Person.class).getResultList();
        Person maxPerson = null;
        int maxGroups = -1;

        for (Person p : people) {
            // Lazy initialization
            p.getGroups().size();
            if (p.getGroups().size() > maxGroups) {
                maxGroups = p.getGroups().size();
                maxPerson = p;
            }
        }
        return maxPerson != null ? maxPerson.getCode() : null;
    } finally {
        em.close();
    }
  }

  // R5

  /**
   * add a new post by a given account
   * 
   * @param authorCode the id of the post author
   * @param text   the content of the post
   * @return a unique id of the post
   */
  public String post(String authorCode, String text) {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();
    try {
      tx.begin();

      Person author = em.find(Person.class, authorCode);
      if (author == null) {
        tx.rollback();
        return null;  
      }
      String postId = UUID.randomUUID().toString().replaceAll("-", "");

      Post post = new Post(postId, author, text, System.currentTimeMillis());

      em.persist(post);

      tx.commit();
      return postId;
    } catch (RuntimeException ex) {
      if (tx.isActive()) tx.rollback();
      throw ex;
    } finally {
      em.close();
    }
  }

  /**
   * retrieves the content of the given post
   * 
   * @param pid    the id of the post
   * @return the content of the post
   */
  public String getPostContent(String pid) {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    try {
      Post post = em.find(Post.class, pid);
      if (post == null) return null;
      return post.getText();
    } finally {
      em.close();
    }
  }

  /**
   * retrieves the timestamp of the given post
   * 
   * @param pid    the id of the post
   * @return the timestamp of the post
   */
  public long getTimestamp(String pid) {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    try {
      Post post = em.find(Post.class, pid);
      if (post == null) return -1L;
      return post.getTimestamp();
    } finally {
      em.close();
    }
  }

  /**
   * returns the list of post of a given author paginated
   * 
   * @param author     author of the post
   * @param pageNo     page number (starting at 1)
   * @param pageLength page length
   * @return the list of posts id
   */
  public List<String> getPaginatedUserPosts(String author, int pageNo, int pageLength) {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    try {
      TypedQuery<Post> query = em.createQuery(
        "SELECT p FROM Post p WHERE p.author.code = :code ORDER BY p.timestamp DESC", Post.class);
      query.setParameter("code", author);
      query.setFirstResult((pageNo - 1) * pageLength);
      query.setMaxResults(pageLength);
      List<Post> posts = query.getResultList();

      List<String> ids = new ArrayList<>();
      for (Post p : posts) {
        ids.add(p.getId());
      }
      return ids;
    } finally {
      em.close();
    }
  }

  /**
   * returns the paginated list of post of friends.
   * The returned list contains the author and the id of a post separated by ":"
   * 
   * @param author     author of the post
   * @param pageNo     page number (starting at 1)
   * @param pageLength page length
   * @return the list of posts key elements
   */
  public List<String> getPaginatedFriendPosts(String author, int pageNo, int pageLength) {
    // TO BE IMPLEMENTED
	EntityManager em = JPAUtil.getEntityManager();
    try {
      Person authorPerson = em.find(Person.class, author);
      if (author == null) return Collections.emptyList();

      // Arkadaş kodlarını topla
      Set<Person> friends = authorPerson.getFriends();
      if (friends.isEmpty()) return Collections.emptyList();

      // Arkadaş kodları listeye al
      List<String> friendCodes = new ArrayList<>();
      for (Person f : friends) {
        friendCodes.add(f.getCode());
      }

      TypedQuery<Post> query = em.createQuery(
        "SELECT p FROM Post p WHERE p.author.code IN :friends ORDER BY p.timestamp DESC", Post.class);
      query.setParameter("friends", friendCodes);
      query.setFirstResult((pageNo - 1) * pageLength);
      query.setMaxResults(pageLength);
      List<Post> posts = query.getResultList();

      List<String> results = new ArrayList<>();
      for (Post p : posts) {
        results.add(p.getAuthor().getCode() + ":" + p.getId());
      }
      return results;

    } finally {
      em.close();
    }
  }

}