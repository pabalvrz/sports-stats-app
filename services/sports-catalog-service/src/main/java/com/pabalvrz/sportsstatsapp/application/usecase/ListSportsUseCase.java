package com.pabalvrz.sportsstatsapp.application.usecase;

import com.pabalvrz.sportsstatsapp.application.result.SportResult;
import com.pabalvrz.sportsstatsapp.domain.ports.out.SportRepositoryPort;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListSportsUseCase {

	private final SportRepositoryPort sportRepository;

	public ListSportsUseCase(SportRepositoryPort sportRepository) {
		this.sportRepository = sportRepository;
	}

	@Transactional(readOnly = true)
	public List<SportResult> execute(Boolean active) {
		var sports = active == null ? sportRepository.findAll() : sportRepository.findByActive(active);
		return sports.stream().map(SportResult::from).toList();
	}
}
