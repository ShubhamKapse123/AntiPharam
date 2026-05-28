package com.pharma.catalog.adapter.inbound.rest;

import com.pharma.catalog.application.service.DrugService;
import com.pharma.catalog.domain.model.Drug;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/drugs")
@RequiredArgsConstructor
public class DrugController {

    private final DrugService drugService;

    @GetMapping
    public Mono<ResponseEntity<Page<Drug>>> getAllDrugs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name,asc") String sort) {
        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        
        return drugService.findAll(pageRequest)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Drug>> getDrugById(@PathVariable Long id) {
        return drugService.findById(id)
                .map(drug -> ResponseEntity.ok().eTag(String.valueOf(drug.getVersion())).body(drug));
    }

    @PostMapping
    public Mono<ResponseEntity<Drug>> createDrug(@RequestBody Drug drug) {
        return drugService.createDrug(drug)
                .map(savedDrug -> ResponseEntity.status(HttpStatus.CREATED).body(savedDrug));
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<Drug>> updateDrug(@PathVariable Long id, @RequestBody Drug drug) {
        return drugService.updateDrug(id, drug)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteDrug(@PathVariable Long id) {
        return drugService.deleteDrug(id)
                .map(v -> ResponseEntity.noContent().build());
    }

    @GetMapping("/search")
    public Mono<ResponseEntity<Page<Drug>>> searchDrugs(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return drugService.search(q, pageRequest)
                .map(ResponseEntity::ok);
    }
}
