package academy.kata.mis.medicalservice.kafka.service;

import academy.kata.mis.medicalservice.dto.kafka.GenerateDocument;

public interface GenerateDocumentProduser {
    void sendDocument(GenerateDocument generateDocument);
}