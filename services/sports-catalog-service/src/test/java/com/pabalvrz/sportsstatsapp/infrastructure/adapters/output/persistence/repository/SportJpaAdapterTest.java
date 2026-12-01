package com.pabalvrz.sportsstatsapp.infrastructure.adapters.output.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pabalvrz.sportsstatsapp.domain.model.Sport;
import com.pabalvrz.sportsstatsapp.infrastructure.adapters.output.persistence.entity.SportJpaEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SportJpaAdapterTest {

	private final SpringDataSportJpaRepository repository = mock(SpringDataSportJpaRepository.class);
	private final SportJpaAdapter adapter = new SportJpaAdapter(repository);

	@Test
	void delegatesBasicPersistenceOperationsAndMapsEntities() {
		UUID id = UUID.randomUUID();
		SportJpaEntity entity = new SportJpaEntity(id, "Football", true);
		when(repository.save(any(SportJpaEntity.class))).thenReturn(entity);
		when(repository.findById(id)).thenReturn(Optional.of(entity));
		when(repository.findByNameMatching("Football")).thenReturn(Optional.of(entity));

		assertThat(adapter.save(Sport.reconstitute(id, "Football", true)).getId()).isEqualTo(id);
		assertThat(adapter.findById(id)).get().extracting(Sport::getName).isEqualTo("Football");
		assertThat(adapter.findByName("Football")).get().extracting(Sport::isActive).isEqualTo(true);
	}

	@Test
	void mapsUnfilteredSports() {
		SportJpaEntity entity = new SportJpaEntity(UUID.randomUUID(), "Tennis", false);
		when(repository.findAll()).thenReturn(List.of(entity));

		assertThat(adapter.findAll()).extracting(Sport::getName).containsExactly("Tennis");
	}

	@Test
	void mapsSportsFilteredByActiveStatus() {
		SportJpaEntity entity = new SportJpaEntity(UUID.randomUUID(), "Football", true);
		when(repository.findByActive(true)).thenReturn(List.of(entity));

		assertThat(adapter.findByActive(true)).extracting(Sport::getName).containsExactly("Football");
	}
}
