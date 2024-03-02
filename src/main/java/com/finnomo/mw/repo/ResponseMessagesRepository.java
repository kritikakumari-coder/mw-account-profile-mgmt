package com.finnomo.mw.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finnomo.mw.model.ResponseMessages;

public interface ResponseMessagesRepository extends JpaRepository<ResponseMessages, String>{
	ResponseMessages findByCode(String code);
}
