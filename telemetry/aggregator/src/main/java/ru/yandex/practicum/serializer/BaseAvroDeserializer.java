package ru.yandex.practicum.serializer;

import com.fasterxml.jackson.databind.json.JsonMapper;
import org.apache.avro.Schema;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.common.serialization.Deserializer;

import java.io.IOException;

public class BaseAvroDeserializer<T extends SpecificRecordBase> implements Deserializer<T> {
    private final Schema schema;
    private DecoderFactory decoderFactory = new DecoderFactory();
    private final JsonMapper jsonMapper = new JsonMapper();

    public BaseAvroDeserializer(Schema schema) {
        this(DecoderFactory.get(), schema);
    }

    public BaseAvroDeserializer(DecoderFactory decoderFactory, Schema schema) {
        this.schema = schema;
        this.decoderFactory = decoderFactory;
    }

    // ...

    @Override
    public T deserialize(String topic, byte[] data) {
        try {
            return jsonMapper.readValue(data, schema.getClass());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}