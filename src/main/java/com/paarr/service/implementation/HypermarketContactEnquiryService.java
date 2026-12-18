package com.paarr.service.implementation;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.time.Instant;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.paarr.dto.*;
import com.paarr.entity.HypermarketContactEnquiryModel;
import com.paarr.repository.HypermarketContactEnquiryRepository;
import com.paarr.util.AWSUtil;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HypermarketContactEnquiryService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> STATUSES = Set.of("New", "In Review", "Replied", "Resolved", "Archived");
    private static final Set<String> SUBJECTS = Set.of("Customer service", "General inquiry", "Store & Retail Information", "Hypermarket & Wholesale", "Events & Activations", "Feedback & Support");
    private final HypermarketContactEnquiryRepository repository;
    private final AWSUtil awsUtil;

    public HypermarketContactEnquiryModelDTO submit(HypermarketContactEnquiryDTO dto) {
        if (dto.getSubject() == null || !SUBJECTS.contains(dto.getSubject())) throw new IllegalArgumentException("Invalid subject");
        if (dto.getEmail() == null || !dto.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("Please provide a valid email address");
        if (dto.getMessage() == null || dto.getMessage().isBlank()) throw new IllegalArgumentException("Message is required");
        String storedUrl = dto.getAttachmentUrl();
        if (dto.getAttachment() != null && !dto.getAttachment().isBlank()) {
            try {
                String encoded = dto.getAttachment();
                int comma = encoded.indexOf(',');
                if (encoded.startsWith("data:") && comma >= 0) encoded = encoded.substring(comma + 1);
                byte[] bytes = Base64.getDecoder().decode(encoded);
                if (bytes.length > MAX_BYTES) throw new IllegalArgumentException("Attachment must not exceed 5 MB");
                String mime = dto.getAttachmentMimeType();
                String name = dto.getAttachmentName();
                String ext = name != null && name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
                boolean validImage = Set.of("jpg", "jpeg", "png", "gif", "webp").contains(ext)
                        && mime != null && mime.startsWith("image/");
                boolean validDocument = ("pdf".equals(ext) && "application/pdf".equals(mime))
                        || ("doc".equals(ext) && "application/msword".equals(mime))
                        || ("docx".equals(ext) && "application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(mime));
                if (!validImage && !validDocument) throw new IllegalArgumentException("Attachment must be an image, PDF, DOC, or DOCX file");
                if (name == null || name.isBlank()) throw new IllegalArgumentException("Attachment name is required");
                String key = "contact_" + UUID.randomUUID();
                String uploaded = awsUtil.saveFile(new ByteArrayInputStream(bytes), key, ext, "category");
                storedUrl = awsUtil.getpreSignedFile(5, uploaded, "category");
            } catch (IllegalArgumentException e) { throw e; }
            catch (Exception e) { throw new RuntimeException("Attachment upload failed", e); }
        }
        HypermarketContactEnquiryModel model = new HypermarketContactEnquiryModel();
        model.setId("cnt_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        model.setSubject(dto.getSubject()); model.setEmail(dto.getEmail()); model.setMessage(dto.getMessage());
        model.setRcsConsent(dto.getRcsConsent()); model.setAttachmentName(dto.getAttachmentName());
        model.setAttachmentMimeType(dto.getAttachmentMimeType()); model.setAttachmentUrl(storedUrl);
        model.setStatus("New"); model.setInternalNotes(""); model.setSubmittedAt(Instant.now());
        return toDto(repository.save(model));
    }

    public HypermarketContactEnquiryPageDTO list(String status, String subject, String search, int page, int limit) {
        int p = Math.max(page, 1), size = limit > 0 ? Math.min(limit, 100) : 20;
        Pageable pageable = PageRequest.of(p - 1, size, Sort.by(Sort.Direction.DESC, "submittedAt"));
        Specification<HypermarketContactEnquiryModel> spec = (r, q, cb) -> cb.conjunction();
        if (status != null && !status.isBlank()) { if (!STATUSES.contains(status)) throw new IllegalArgumentException("Invalid enquiry status"); spec = spec.and((r,q,cb)->cb.equal(r.get("status"), status)); }
        if (subject != null && !subject.isBlank()) spec = spec.and((r,q,cb)->cb.equal(r.get("subject"), subject));
        if (search != null && !search.isBlank()) { String s = "%" + search.toLowerCase(Locale.ROOT) + "%"; spec = spec.and((r,q,cb)->cb.or(cb.like(cb.lower(r.get("email")),s),cb.like(cb.lower(r.get("subject")),s),cb.like(cb.lower(r.get("message")),s),cb.like(cb.lower(r.get("internalNotes")),s))); }
        Page<HypermarketContactEnquiryModel> result = repository.findAll(spec, pageable);
        HypermarketContactEnquiryPageDTO out = new HypermarketContactEnquiryPageDTO();
        out.setItems(result.getContent().stream().map(this::toDto).collect(Collectors.toList()));
        PaginationDTO pagination = new PaginationDTO(); pagination.setTotal(result.getTotalElements()); pagination.setPage(p); pagination.setLimit(size); pagination.setTotalPages(result.getTotalPages()); out.setPagination(pagination); return out;
    }
    public HypermarketContactEnquiryModelDTO get(String id) { return toDto(repository.findById(id).orElseThrow(() -> new RuntimeException("Contact enquiry not found"))); }
    public HypermarketContactEnquiryModelDTO update(String id, HypermarketContactEnquiryStatusDTO dto) {
        HypermarketContactEnquiryModel model = repository.findById(id).orElseThrow(() -> new RuntimeException("Contact enquiry not found"));
        if (dto.getStatus() == null || !STATUSES.contains(dto.getStatus())) throw new IllegalArgumentException("Invalid enquiry status");
        model.setStatus(dto.getStatus()); if (dto.getInternalNotes() != null) model.setInternalNotes(dto.getInternalNotes()); return toDto(repository.save(model));
    }
    public void delete(String id) { if (!repository.existsById(id)) throw new RuntimeException("Contact enquiry not found"); repository.deleteById(id); }
    private HypermarketContactEnquiryModelDTO toDto(HypermarketContactEnquiryModel m) { HypermarketContactEnquiryModelDTO d = new HypermarketContactEnquiryModelDTO(); d.setId(m.getId()); d.setSubject(m.getSubject()); d.setEmail(m.getEmail()); d.setMessage(m.getMessage()); d.setRcsConsent(m.getRcsConsent()); d.setAttachmentName(m.getAttachmentName()); d.setAttachmentMimeType(m.getAttachmentMimeType()); d.setAttachmentUrl(m.getAttachmentUrl()); d.setStatus(m.getStatus()); d.setInternalNotes(m.getInternalNotes()); d.setSubmittedAt(m.getSubmittedAt()); return d; }
}
