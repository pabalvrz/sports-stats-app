package com.pabalvrz.sportsstatsapp.application.usecase;

import com.pabalvrz.sportsstatsapp.application.exception.SportNotFoundException;
import com.pabalvrz.sportsstatsapp.application.result.SportResult;
import com.pabalvrz.sportsstatsapp.domain.ports.out.SportRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetSportByNameUseCase {

	private final SportRepositoryPort sportRepository;

	public GetSportByNameUseCase(SportRepositoryPort sportRepository) {
		this.sportRepository = sportRepository;
	}

	@Transactional(readOnly = true)
	public SportResult execute(String name) {
		return sportRepository.findByName(name)
				.map(SportResult::from)
				.orElseThrow(() -> new SportNotFoundException(name));
	}
}
