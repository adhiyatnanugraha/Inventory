package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvUser;
import com.sayurbox.backend.persistence.domain.InvUserCategory;
import com.sayurbox.backend.persistence.repository.InvUserCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvUserCategoriesDao {
	public static final Sort ID_DESC_SORT = Sort.by(Sort.Order.desc("id"));

	@Autowired
	private InvUserCategoryRepository repository;

	public InvUserCategory get(Long id) {
		Optional<InvUserCategory> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvUserCategory save(InvUserCategory obj) {
		return repository.save(obj);
	}

	public List<InvUserCategory> save(List<InvUserCategory> obj) {
		return repository.saveAll(obj);
	}

	public List<InvUserCategory> findAll() {
		return repository.findAll();
	}

	public List<InvUserCategory> findByUser(InvUser user) {
		return repository.findByUser(user);
	}
	public List<InvUserCategory> findByUserMail(String email) {
		return repository.findByUserMail(email);
	}

	public List<InvUserCategory> getInvUserCategory() {
		Pageable pageable = PageRequest.of(0, 1, ID_DESC_SORT);
		return repository.findAll(pageable).toList();
	}

	public void delete(InvUserCategory obj) {
		repository.delete(obj);
	}

	public void deleteAll(List<InvUserCategory> listObj) {
		repository.deleteAll(listObj);
	}

}
