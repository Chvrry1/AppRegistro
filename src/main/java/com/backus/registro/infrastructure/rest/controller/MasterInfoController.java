package com.backus.registro.infrastructure.rest.controller;

import com.backus.registro.application.service.MasterInfoService;
import com.backus.registro.domain.model.MasterProductInfo;
import com.backus.registro.domain.model.Stores;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/master-info")
@RequiredArgsConstructor
public class MasterInfoController {

    private final MasterInfoService masterInfoService;

    @GetMapping("/{store}")
    public ResponseEntity<MasterProductInfo> getByStore(
            @PathVariable Stores store
    ) {
        return ResponseEntity.ok(
                masterInfoService.getByStore(store)
        );
    }

    @PostMapping
    public ResponseEntity<MasterProductInfo> save(
            @RequestBody MasterProductInfo masterProductInfo
    ) {
        return ResponseEntity.ok(
                masterInfoService.save(masterProductInfo)
        );
    }

    @DeleteMapping("/{store}")
    public ResponseEntity<Void> deleteByStore(
            @PathVariable Stores store
    ) {
        masterInfoService.deleteByStore(store);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/import")
    public ResponseEntity<?> importMaster(@RequestParam("file") MultipartFile file) {
        try {
            // Log para saber que el archivo llegó
            System.out.println("📥 Recibiendo archivo: " + file.getOriginalFilename() + " (" + file.getSize() + " bytes)");

            masterInfoService.importMasterFile(file.getInputStream());
            return ResponseEntity.ok().build();
        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body("Error: " + e.getMessage());
        }
    }
}
