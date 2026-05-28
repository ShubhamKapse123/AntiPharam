package com.pharma.catalog.application.service;

import com.pharma.catalog.domain.exception.DrugNotFoundException;
import com.pharma.catalog.domain.model.Drug;
import com.pharma.catalog.infrastructure.persistence.DrugRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
public class DrugService {

    private final DrugRepository drugRepository;

    @Cacheable(value = "drugs", key = "#id")
    @Transactional(readOnly = true)
    public Mono<Drug> findById(Long id) {
        return Mono.fromCallable(() -> drugRepository.findById(id)
                .orElseThrow(() -> new DrugNotFoundException("Drug not found with id: " + id)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Transactional(readOnly = true)
    public Mono<Page<Drug>> findAll(Pageable pageable) {
        return Mono.fromCallable(() -> drugRepository.findAll(pageable))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Transactional(readOnly = true)
    public Mono<Page<Drug>> search(String keyword, Pageable pageable) {
        return Mono.fromCallable(() -> drugRepository.searchByName(keyword + "*", pageable))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Transactional
    @CacheEvict(value = "drugs", allEntries = true)
    public Mono<Drug> createDrug(Drug drug) {
        log.info("START createDrug code={} traceId={}", drug.getDrugCode(), MDC.get("traceId"));
        return Mono.fromCallable(() -> {
            Drug saved = drugRepository.save(drug);
            log.info("END createDrug id={} traceId={}", saved.getId(), MDC.get("traceId"));
            return saved;
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Transactional
    @CacheEvict(value = "drugs", key = "#id")
    public Mono<Drug> updateDrug(Long id, Drug drugDetails) {
        log.info("START updateDrug id={} traceId={}", id, MDC.get("traceId"));
        return Mono.fromCallable(() -> {
            Drug drug = drugRepository.findById(id)
                    .orElseThrow(() -> new DrugNotFoundException("Drug not found with id: " + id));
            drug.setName(drugDetails.getName());
            drug.setCategory(drugDetails.getCategory());
            drug.setStatus(drugDetails.getStatus());
            drug.setManufacturerId(drugDetails.getManufacturerId());
            Drug updated = drugRepository.save(drug);
            log.info("END updateDrug id={} traceId={}", id, MDC.get("traceId"));
            return updated;
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Transactional
    @CacheEvict(value = "drugs", key = "#id")
    public Mono<Void> deleteDrug(Long id) {
        log.info("START deleteDrug id={} traceId={}", id, MDC.get("traceId"));
        return Mono.fromRunnable(() -> {
            if (!drugRepository.existsById(id)) {
                throw new DrugNotFoundException("Drug not found with id: " + id);
            }
            drugRepository.deleteById(id);
            log.info("END deleteDrug id={} traceId={}", id, MDC.get("traceId"));
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }
}
