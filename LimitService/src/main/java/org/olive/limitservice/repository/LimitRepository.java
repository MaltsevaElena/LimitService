package org.olive.limitservice.repository;

import org.olive.limitservice.entity.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * LimitRepository.
 *
 * @author Elena Maltseva
 */
@Repository
public interface LimitRepository extends JpaRepository<Limit, Long> {

}
