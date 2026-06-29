package sk.tuke.gamestudio.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.tuke.gamestudio.entity.Rating;

import jakarta.persistence.*;



@Service
@Transactional
public class RatingServiceJPA implements RatingService {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void setRating(Rating rating) throws RatingException {
        try {
            // Проверяем, есть ли уже рейтинг от этого игрока для этой игры
            Rating existingRating = entityManager.createNamedQuery("Rating.getRating", Rating.class)
                    .setParameter("game", rating.getGame())
                    .setParameter("player", rating.getPlayer())
                    .getResultStream().findFirst().orElse(null);

            if (existingRating != null) {
                // Если есть — обновляем данные в найденном объекте
                existingRating.setRating(rating.getRating());
                existingRating.setRatedAt(rating.getRatedAt());
            } else {
                // Если нет — сохраняем новый
                entityManager.persist(rating);
            }
        } catch (Exception e) {
            throw new RatingException("Problem inserting/updating rating", e);
        }
    }

    @Override
    public int getAverageRating(String game) throws RatingException {
        try {
            Double avg = entityManager.createNamedQuery("Rating.getAverageRating", Double.class)
                    .setParameter("game", game)
                    .getSingleResult();
            return avg != null && !avg.isNaN() ? (int) Math.round(avg) : 0;
        } catch (NoResultException e) {
            return 0;
        } catch (Exception e) {
            throw new RatingException("Problem selecting average rating", e);
        }
    }

    @Override
    public int getRating(String game, String player) throws RatingException {
        try {
            Rating r = entityManager.createNamedQuery("Rating.getRating", Rating.class)
                    .setParameter("game", game)
                    .setParameter("player", player)
                    .getResultStream().findFirst().orElse(null);
            return r != null ? r.getRating() : 0;
        } catch (Exception e) {
            throw new RatingException("Problem selecting rating", e);
        }
    }

    @Override
    public void resetRatings() throws RatingException {
        try {
            entityManager.createNamedQuery("Rating.resetRating").executeUpdate();
        } catch (Exception e) {
            e.printStackTrace(); // ВОТ ЭТО
            throw new RatingException("Problem deleting ratings", e);
        }
    }

}