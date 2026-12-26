package antifraud.mapper;

import antifraud.dto.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "region", source = "region.code")
    Transaction toDto(antifraud.entity.Transaction transaction);

    @Mapping(target = "region", ignore = true)
    antifraud.entity.Transaction toEntity(Transaction dto);
}
