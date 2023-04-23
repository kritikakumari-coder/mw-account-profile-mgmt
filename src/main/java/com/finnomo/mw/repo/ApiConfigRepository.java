package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.finnomo.mw.enums.ActionType;
import com.finnomo.mw.model.ApiConfig;

@Repository
public interface ApiConfigRepository extends JpaRepository<ApiConfig, Long> {

	ApiConfig findByType(ActionType actionType);

}
