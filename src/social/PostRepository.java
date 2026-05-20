package social;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class PostRepository extends GenericRepository<Post, String> {

    private EntityManager em;

    public PostRepository(EntityManager em) {
        super(Post.class);
        this.em = em;
    }

    public void save(Post post) {
        em.persist(post);
    }

    public Post find(String id) {
        return em.find(Post.class, id);
    }

    public List<Post> findPostsByAuthor(String authorCode) {
        TypedQuery<Post> query = em.createQuery(
            "SELECT p FROM Post p WHERE p.author.code = :authorCode ORDER BY p.timestamp DESC", Post.class);
        query.setParameter("authorCode", authorCode);
        return query.getResultList();
    }

    public List<Post> findPostsByAuthors(List<String> authorCodes) {
        if (authorCodes.isEmpty()) return List.of();

        TypedQuery<Post> query = em.createQuery(
            "SELECT p FROM Post p WHERE p.author.code IN :authorCodes ORDER BY p.timestamp DESC", Post.class);
        query.setParameter("authorCodes", authorCodes);
        return query.getResultList();
    }
}
