package dev.practice.banking.instrument;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface InstrumentRepository extends JpaRepository<Instrument, Long> {
    List<Instrument> findAllByTypeOrderByIdAsc(Instrument.Type type);
    List<Instrument> findAllByOrderByIdAsc();
}
