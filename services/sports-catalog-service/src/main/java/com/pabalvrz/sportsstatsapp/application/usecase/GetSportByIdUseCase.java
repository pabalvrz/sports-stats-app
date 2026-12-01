package com.pabalvrz.sportsstatsapp.application.usecase;

import com.pabalvrz.sportsstatsapp.application.exception.SportNotFoundException;
import com.pabalvrz.sportsstatsapp.application.result.SportResult;
import com.pabalvrz.sportsstatsapp.domain.ports.out.SportRepositoryPort;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetSportByIdUseCase {

	private final SportRepositoryPort sportRepository;

	public GetSportByIdUseCase(SportRepositoryPort sportRepository) {
		this.sportRepository = sportRepository;
	}

	@Transactional(readOnly = true)
	public SportResult execute(UUID id) {
		return sportRepository.findById(id)
				.map(SportResult::from)
				.orElseThrow(() -> new SportNotFoundException(id));
	}
}
