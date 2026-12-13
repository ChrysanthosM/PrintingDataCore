package org.masouras.control.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.Validate;
import org.masouras.control.converter.XmlConverterService;
import org.masouras.model.maria.schema.jpa.control.xml.XmlBatchList;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
@Slf4j
public class BatchControlService {
    private final XmlConverterService xmlConverterService;

    public <TBatch, T> List<T> getBatchList(byte[] fromXmlByteArray, Class<TBatch> batchType,
                                            Function<TBatch, List<T>> batchItemsExtractor) {
        Validate.isTrue(ArrayUtils.isNotEmpty(fromXmlByteArray), "fromXmlByteArray is null");
        String xml = new String(fromXmlByteArray, StandardCharsets.UTF_8);
        return getBatchList(xml, batchType, batchItemsExtractor);
    }

    public List<?> getBatchList(byte[] fromXmlByteArray, Class<? extends XmlBatchList<?>> batchType) {
        Validate.isTrue(ArrayUtils.isNotEmpty(fromXmlByteArray), "fromXmlByteArray is null");
        Validate.notNull(batchType, "batchType must not be null");
        String xml = new String(fromXmlByteArray, StandardCharsets.UTF_8);
        try {
            XmlBatchList<?> batch = xmlConverterService.fromXml(xml, batchType);
            List<?> batchItems = batch.xmlList();
            return batchItems == null ? Collections.emptyList() : batchItems;
        } catch (JsonProcessingException e) {
            log.error("getBatchList failed with message: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public <TBatch, T> List<T> getBatchList(String fromXmlString, Class<TBatch> batchType,
                                            Function<TBatch, List<T>> batchItemsExtractor) {
        Validate.notBlank(fromXmlString);
        Validate.notNull(batchType, "batchType must not be null");
        Validate.notNull(batchItemsExtractor, "batchItemsExtractor must not be null");
        try {
            return batchItemsExtractor.apply(xmlConverterService.fromXml(fromXmlString, batchType));
        } catch (JsonProcessingException e) {
            log.error("getBatchList failed with message: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
}
