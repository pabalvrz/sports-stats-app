package com.pabalvrz.sportsstatsapp.application.usecase;

import com.pabalvrz.sportsstatsapp.application.result.SportResult;
import com.pabalvrz.sportsstatsapp.domain.model.Sport;
import com.pabalvrz.sportsstatsapp.domain.ports.out.SportRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateSportUseCase {

	private final SportRepositoryPort sportRepository;

	public CreateSportUseCase(SportRepositoryPort sportRepository) {
		this.sportRepository = sportRepository;
	}

	@Transactional
	public SportResult execute(String name) {
		Sport sport = sportRepository.save(Sport.create(name));

		return SportResult.from(sport);
	}
}
