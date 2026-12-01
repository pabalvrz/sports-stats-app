package com.pabalvrz.sportsstatsapp.infrastructure.adapters.input.rest.controller;

import com.pabalvrz.sportsstatsapp.application.result.SportResult;
import com.pabalvrz.sportsstatsapp.application.usecase.CreateSportUseCase;
import com.pabalvrz.sportsstatsapp.application.usecase.UpdateSportUseCase;
import com.pabalvrz.sportsstatsapp.application.usecase.ActivateSportUseCase;
import com.pabalvrz.sportsstatsapp.application.usecase.DeactivateSportUseCase;
import com.pabalvrz.sportsstatsapp.application.usecase.GetSportByIdUseCase;
import com.pabalvrz.sportsstatsapp.application.usecase.GetSportByNameUseCase;
import com.pabalvrz.sportsstatsapp.application.usecase.ListSportsUseCase;
import com.pabalvrz.sportsstatsapp.infrastructure.adapters.input.rest.request.CreateSportRequest;
import com.pabalvrz.sportsstatsapp.infrastructure.adapters.input.rest.request.UpdateSportRequest;
import com.pabalvrz.sportsstatsapp.infrastructure.adapters.input.rest.response.SportResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/sports")
public class SportController {

	private final CreateSportUseCase createSportUseCase;
	private final UpdateSportUseCase updateSportUseCase;
	private final ActivateSportUseCase activateSportUseCase;
	private final DeactivateSportUseCase deactivateSportUseCase;
	private final GetSportByIdUseCase getSportByIdUseCase;
	private final GetSportByNameUseCase getSportByNameUseCase;
	private final ListSportsUseCase listSportsUseCase;

	public SportController(
			CreateSportUseCase createSportUseCase,
			UpdateSportUseCase updateSportUseCase,
			ActivateSportUseCase activateSportUseCase,
			DeactivateSportUseCase deactivateSportUseCase,
			GetSportByIdUseCase getSportByIdUseCase,
			GetSportByNameUseCase getSportByNameUseCase,
			ListSportsUseCase listSportsUseCase
	) {
		this.createSportUseCase = createSportUseCase;
		this.updateSportUseCase = updateSportUseCase;
		this.activateSportUseCase = activateSportUseCase;
		this.deactivateSportUseCase = deactivateSportUseCase;
		this.getSportByIdUseCase = getSportByIdUseCase;
		this.getSportByNameUseCase = getSportByNameUseCase;
		this.listSportsUseCase = listSportsUseCase;
	}

	@PostMapping
	public ResponseEntity<SportResponse> create(@Valid @RequestBody CreateSportRequest request) {
		SportResult sport = createSportUseCase.execute(request.name());

		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(sport.id())
				.toUri();

		return ResponseEntity.created(location)
				.body(SportResponse.from(sport));
	}

	@GetMapping("/{id}")
	public ResponseEntity<SportResponse> getById(@PathVariable UUID id) {
		SportResult sport = getSportByIdUseCase.execute(id);

		return ResponseEntity.ok(SportResponse.from(sport));
	}

	@GetMapping("/by-name/{name}")
	public ResponseEntity<SportResponse> getByName(@PathVariable String name) {
		SportResult sport = getSportByNameUseCase.execute(name);

		return ResponseEntity.ok(SportResponse.from(sport));
	}

	@PutMapping("/{id}")
	public ResponseEntity<SportResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateSportRequest request) {
		SportResult sport = updateSportUseCase.execute(id, request.name());

		return ResponseEntity.ok(SportResponse.from(sport));
	}

	@PatchMapping("/{id}/activate")
	public ResponseEntity<SportResponse> activate(@PathVariable UUID id) {
		SportResult sport = activateSportUseCase.execute(id);

		return ResponseEntity.ok(SportResponse.from(sport));
	}

	@PatchMapping("/{id}/deactivate")
	public ResponseEntity<SportResponse> deactivate(@PathVariable UUID id) {
		SportResult sport = deactivateSportUseCase.execute(id);

		return ResponseEntity.ok(SportResponse.from(sport));
	}

	@GetMapping
	public ResponseEntity<List<SportResponse>> list(@RequestParam(required = false) Boolean active) {
		List<SportResponse> sports = listSportsUseCase.execute(active).stream()
				.map(SportResponse::from)
				.toList();

		return ResponseEntity.ok(sports);
	}
}
