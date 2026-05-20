package social;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class GroupRepository extends GenericRepository<Group, String> {

  
    
    private EntityManager em;

    public GroupRepository(EntityManager em) {
      super(Group.class);
      this.em = em;
    }

    public void save(Group g) {
        em.persist(g);
    }

    public Group find(String name) {
        return em.find(Group.class, name);
    }

    public List<Group> findAll() {
        TypedQuery<Group> query = em.createQuery("SELECT g FROM Group g", Group.class);
        return query.getResultList();
    }

    public void delete(Group g) {
        em.remove(g);
    }
  }

