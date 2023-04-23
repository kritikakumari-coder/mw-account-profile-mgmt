/**
 * 
 */
package com.finnomo.mw.service;

import javax.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Pageable;


/**
 * @author shiv1.pandey
 *
 */
public interface ListAgentService<T,R> {

	R listAgents(Pageable pageable, T t, HttpServletRequest request);

	R listAgents(Pageable pageable, String api, HttpServletRequest request);

}
