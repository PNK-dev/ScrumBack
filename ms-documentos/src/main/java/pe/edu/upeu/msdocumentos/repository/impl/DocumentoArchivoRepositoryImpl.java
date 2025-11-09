package pe.edu.upeu.msdocumentos.repository.impl;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Repository;

import pe.edu.upeu.msdocumentos.domain.DocumentoArchivoInfo;
import pe.edu.upeu.msdocumentos.domain.enums.DocumentType;
import pe.edu.upeu.msdocumentos.repository.DocumentoArchivoRepository;
import com.mongodb.client.gridfs.model.GridFSFile;

@Repository
public class DocumentoArchivoRepositoryImpl implements DocumentoArchivoRepository {

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Override
    public String store(InputStream content, String filename, String contentType, Map<String, Object> metadata) {
        Document meta = new Document();
        if (metadata != null) meta.putAll(metadata);
        ObjectId id = gridFsTemplate.store(content, filename, contentType, meta);
        return id != null ? id.toHexString() : null;
    }

    @Override
    public Optional<DocumentoArchivoInfo> findInfoById(String id) {
        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(new ObjectId(id))));
        if (file == null) return Optional.empty();
        return Optional.of(toInfo(file));
    }

    @Override
    public List<DocumentoArchivoInfo> findAll() {
        List<DocumentoArchivoInfo> list = new ArrayList<>();
        for (GridFSFile f : gridFsTemplate.find(new Query())) {
            list.add(toInfo(f));
        }
        return list;
    }

    @Override
    public List<DocumentoArchivoInfo> listPaged(int page, int size) {
        Query q = new Query().skip((long) page * size).limit(size);
        List<DocumentoArchivoInfo> list = new ArrayList<>();
        for (GridFSFile f : gridFsTemplate.find(q)) {
            list.add(toInfo(f));
        }
        return list;
    }

    @Override
    public long count() {
        return gridFsTemplate.find(new Query()).into(new ArrayList<>()).size();
    }

    @Override
    public Optional<InputStream> openStreamById(String id) {
        GridFSFile file = gridFsTemplate.findOne(Query.query(Criteria.where("_id").is(new ObjectId(id))));
        if (file == null) return Optional.empty();
        GridFsResource resource = gridFsTemplate.getResource(file);
        try {
            return Optional.of(resource.getInputStream());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public void deleteById(String id) {
        gridFsTemplate.delete(Query.query(Criteria.where("_id").is(new ObjectId(id))));
    }

    @Override
    public Optional<DocumentoArchivoInfo> findOneByMetadata(String key, Object value) {
        if (key == null || key.isBlank()) return Optional.empty();
        Query q = Query.query(Criteria.where("metadata." + key).is(value));
        GridFSFile file = gridFsTemplate.findOne(q);
        if (file == null) return Optional.empty();
        return Optional.of(toInfo(file));
    }

    @Override
    public Optional<InputStream> openStreamByMetadata(String key, Object value) {
        if (key == null || key.isBlank()) return Optional.empty();
        Query q = Query.query(Criteria.where("metadata." + key).is(value));
        GridFSFile file = gridFsTemplate.findOne(q);
        if (file == null) return Optional.empty();
        GridFsResource resource = gridFsTemplate.getResource(file);
        try {
            return Optional.of(resource.getInputStream());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<DocumentoArchivoInfo> findAllByMetadata(Map<String, Object> metadataFilters) {
        Query q = buildMetadataQuery(metadataFilters);
        List<DocumentoArchivoInfo> list = new ArrayList<>();
        for (GridFSFile f : gridFsTemplate.find(q)) {
            list.add(toInfo(f));
        }
        return list;
    }

    @Override
    public Optional<DocumentoArchivoInfo> findLatestByMetadata(Map<String, Object> metadataFilters) {
        Query q = buildMetadataQuery(metadataFilters).with(Sort.by(Sort.Direction.DESC, "uploadDate")).limit(1);
        GridFSFile file = gridFsTemplate.findOne(q);
        if (file == null) return Optional.empty();
        return Optional.of(toInfo(file));
    }

    private Query buildMetadataQuery(Map<String, Object> metadataFilters) {
        if (metadataFilters == null || metadataFilters.isEmpty()) {
            return new Query();
        }
        List<Criteria> cs = new ArrayList<>();
        for (Map.Entry<String, Object> e : metadataFilters.entrySet()) {
            if (e.getKey() == null || e.getKey().isBlank() || e.getValue() == null) continue;
            cs.add(Criteria.where("metadata." + e.getKey()).is(e.getValue()));
        }
        Criteria c = cs.isEmpty() ? new Criteria() : new Criteria().andOperator(cs);
        return new Query(c);
    }

    private DocumentoArchivoInfo toInfo(GridFSFile file) {
        Map<String, Object> meta = new HashMap<>();
        Document m = (Document) file.getMetadata();
        if (m != null) meta.putAll(m);
        String contentType = m != null ? m.getString("_contentType") : null; // Spring agrega _contentType
        DocumentType type = classify(contentType != null ? contentType : "");
        return new DocumentoArchivoInfo(
            file.getObjectId().toHexString(),
            file.getFilename(),
            contentType,
            file.getLength(),
            file.getUploadDate(),
            meta,
            type
        );
    }

    private DocumentType classify(String mime) {
        if (mime == null) return DocumentType.OTHER;
        if (mime.equals("application/pdf")) return DocumentType.PDF;
        if (mime.equals("application/msword") || mime.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")) return DocumentType.WORD;
        if (mime.equals("application/vnd.ms-excel") || mime.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) return DocumentType.EXCEL;
        if (mime.equals("application/vnd.ms-powerpoint") || mime.equals("application/vnd.openxmlformats-officedocument.presentationml.presentation")) return DocumentType.POWERPOINT;
        if (mime.equals("text/plain")) return DocumentType.TEXT;
        return DocumentType.OTHER;
    }
}

