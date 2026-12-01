package com.pabalvrz.sportsstatsapp.application.usecase;

import com.pabalvrz.sportsstatsapp.application.exception.SportNotFoundException;
import com.pabalvrz.sportsstatsapp.application.result.SportResult;
import com.pabalvrz.sportsstatsapp.domain.model.Sport;
import com.pabalvrz.sportsstatsapp.domain.ports.out.SportRepositoryPort;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateSportUseCase {

	private final SportRepositoryPort sportRepository;

	public UpdateSportUseCase(SportRepositoryPort sportRepository) {
		this.sportRepository = sportRepository;
	}

	@Transactional
	public SportResult execute(UUID id, String name) {
		Sport sport = sportRepository.findById(id)
				.orElseThrow(() -> new SportNotFoundException(id));

		return SportResult.from(sportRepository.save(sport.rename(name)));
	}
}
