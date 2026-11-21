package ru.mirea.businesstripsystem.businesstripsystem.config;

import java.util.Map;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "BusinessTripSystem — API командировок",
        version = "1.0",
        description = "Создайте сотрудника, затем командировку с его ID. Билеты и проживание "
                + "можно добавить до начала поездки, расходы — после согласования."))
public class OpenApiConfig {
    public static final String BAD_REQUEST = "#/components/responses/BadRequest";
    public static final String NOT_FOUND = "#/components/responses/NotFound";
    public static final String CONFLICT = "#/components/responses/Conflict";

    @Bean
    OpenAPI businessTripOpenApi() {
        var fieldError = new ObjectSchema()
                .addProperty("field", new StringSchema().example("limit"))
                .addProperty("message", new StringSchema().example("Должен быть неотрицательным"));
        var problem = new ObjectSchema()
                .addProperty("type", new StringSchema())
                .addProperty("title", new StringSchema())
                .addProperty("status", new IntegerSchema())
                .addProperty("detail", new StringSchema())
                .addProperty("instance", new StringSchema())
                .addProperty("errors", new ArraySchema().items(fieldError)
                        .description("Список полей с ошибками валидации. Может отсутствовать."));

        return new OpenAPI().components(new Components()
                .addSchemas("ApiProblem", problem)
                .addResponses("BadRequest", problemResponse("Неверный формат или параметры запроса",
                        400, "Bad Request", "Проверьте параметры запроса", "/employees"))
                .addResponses("NotFound", problemResponse("Запись или связанный объект не найден",
                        404, "Not Found", "Сотрудник не найден: 42", "/employees/42"))
                .addResponses("Conflict", problemResponse("Дубликат или нарушение бизнес-правила",
                        409, "Conflict", "Сотрудник с таким email уже существует.", "/employees")));
    }

    private ApiResponse problemResponse(String description, int status, String title, String detail, String instance) {
        return new ApiResponse().description(description).content(new Content()
                .addMediaType("application/problem+json", new MediaType()
                        .schema(new Schema<>().$ref("#/components/schemas/ApiProblem"))
                        .example(Map.of("status", status, "title", title, "detail", detail, "instance", instance))));
    }
}
