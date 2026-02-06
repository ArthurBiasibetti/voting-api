package com.arthur.votacao.dto.view;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "tipo"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TextItemViewDTO.class, name = "TEXTO"),
        @JsonSubTypes.Type(value = InputTextItemViewDTO.class, name = "INPUT_TEXTO"),
        @JsonSubTypes.Type(value = InputNumericItemViewDTO.class, name = "INPUT_NUMERO"),
        @JsonSubTypes.Type(value = InputDataItemViewDTO.class, name = "INPUT_DATA")
})
public sealed interface FormItemView permits TextItemViewDTO, InputTextItemViewDTO, InputNumericItemViewDTO, InputDataItemViewDTO {

}
