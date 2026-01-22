package com.booknplay.turf.controller;

import com.booknplay.turf.dto.TurfApprovalRequest;
import com.booknplay.turf.dto.TurfRequest;
import com.booknplay.turf.dto.TurfResponse;
import com.booknplay.turf.dto.TurfSlotRequest;
import com.booknplay.turf.dto.TurfSlotResponse;
import com.booknplay.turf.service.TurfManagementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/turfs")
public class TurfController {

    private final TurfManagementService turfManagementService;

    public TurfController(TurfManagementService turfManagementService) {
        this.turfManagementService = turfManagementService;
    }

    @PostMapping
    public ResponseEntity<TurfResponse> createTurf(@Valid @RequestBody TurfRequest request) {
        return ResponseEntity.ok(turfManagementService.createTurf(request));
    }

    @PutMapping("/{turfId}")
    public ResponseEntity<TurfResponse> updateTurf(@PathVariable("turfId") Long turfId,
                                                   @Valid @RequestBody TurfRequest request) {
        return ResponseEntity.ok(turfManagementService.updateTurf(turfId, request));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<TurfResponse>> ownerTurfs(@PathVariable("ownerId") Long ownerId) {
        return ResponseEntity.ok(turfManagementService.findByOwner(ownerId));
    }

    @GetMapping("/approved")
    public ResponseEntity<List<TurfResponse>> approved(@RequestParam(value = "indoor", required = false) Boolean indoor) {
        return ResponseEntity.ok(turfManagementService.listApproved(indoor));
    }

    @GetMapping
    public ResponseEntity<List<TurfResponse>> getAllTurfs() {
        return ResponseEntity.ok(turfManagementService.listAll());
    }

    @PostMapping("/{turfId}/slots")
    public ResponseEntity<TurfSlotResponse> addSlot(@PathVariable("turfId") Long turfId,
                                                    @Valid @RequestBody TurfSlotRequest request) {
        return ResponseEntity.ok(turfManagementService.addSlot(turfId, request));
    }

    @GetMapping("/{turfId}/slots")
    public ResponseEntity<List<TurfSlotResponse>> listSlots(@PathVariable("turfId") Long turfId) {
        return ResponseEntity.ok(turfManagementService.listSlots(turfId));
    }

    @GetMapping("/admin/pending")
    public ResponseEntity<List<TurfResponse>> listPending() {
        return ResponseEntity.ok(turfManagementService.listPending());
    }

    @PatchMapping("/admin/{turfId}/status")
    public ResponseEntity<TurfResponse> updateStatus(@PathVariable("turfId") Long turfId,
                                                     @Valid @RequestBody TurfApprovalRequest request) {
        return ResponseEntity.ok(turfManagementService.changeStatus(turfId, request));
    }
}

