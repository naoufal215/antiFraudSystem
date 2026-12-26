package antifraud.configuration;

import antifraud.entity.WorldRegion;
import antifraud.entity.FraudLimit;
import antifraud.repository.WorldRegionRepository;
import antifraud.repository.FraudLimitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InitDatabase implements CommandLineRunner {

    private WorldRegionRepository worldRegionRepository;
    private final FraudLimitRepository fraudLimitRepository;

    public InitDatabase(WorldRegionRepository worldRegionRepository,
                        FraudLimitRepository fraudLimitRepository) {
        this.worldRegionRepository = worldRegionRepository;
        this.fraudLimitRepository = fraudLimitRepository;
    }


    @Override
    public void run(String... args) {
        List<WorldRegion> regions = List.of(
                new WorldRegion("EAP", "East Asia and Pacific"),
                new WorldRegion("ECA", "Europe and Central Asia"),
                new WorldRegion("HIC", "High-Income countries"),
                new WorldRegion("LAC", "Latin America and the Caribbean"),
                new WorldRegion("MENA", "The Middle East and North Africa"),
                new WorldRegion("SA", "South Asia"),
                new WorldRegion("SSA", "Sub-Saharan Africa")
        );
        for (WorldRegion region : regions) {
            if (worldRegionRepository.findByCode(region.getCode()).isEmpty()) {
                worldRegionRepository.save(region);
            }
        }
        if (fraudLimitRepository.findById("ALLOWED").isEmpty()) {
            fraudLimitRepository.save(new FraudLimit("ALLOWED", 200));
        }
        if (fraudLimitRepository.findById("MANUAL").isEmpty()) {
            fraudLimitRepository.save(new FraudLimit("MANUAL", 1500));
        }
    }
}
