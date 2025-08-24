package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvUser;
import com.sayurbox.backend.persistence.repository.InvUserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Slf4j
public class InvUserDao {
	public static final Sort ID_DESC_SORT = Sort.by(Sort.Order.desc("id"));

	@Autowired
	private InvUserRepository repository;

	public InvUser get(Long id) {
		Optional<InvUser> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvUser save(InvUser obj) {
		return repository.save(obj);
	}

	public List<InvUser> save(List<InvUser> obj) {
		return repository.saveAll(obj);
	}

	public List<InvUser> findAll() {
		return repository.findAll();
	}

	public List<InvUser> findByEmail(String email) {
		return repository.findByEmailContaining(email);
	}

	public List<InvUser> getInvUser() {
		Pageable pageable = PageRequest.of(0, 1, ID_DESC_SORT);
		return repository.findAll(pageable).toList();
	}

	public void delete(InvUser obj) {
		repository.delete(obj);
	}

	public void deleteAll(List<InvUser> listObj) {
		repository.deleteAll(listObj);
	}

	public InvUser getByEmail(String email){
		return repository.findByEmail(email);
	}

}
