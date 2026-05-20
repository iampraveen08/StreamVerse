package com.enveu.streamverse.repository;

import com.enveu.streamverse.mongo.ContentMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContentMetadataRepository extends MongoRepository<ContentMetadata, String> {
}
