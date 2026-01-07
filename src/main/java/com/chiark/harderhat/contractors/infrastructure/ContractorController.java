package com.chiark.harderhat.contractors.infrastructure;

import com.chiark.harderhat.contractors.ContractorService;
import com.chiark.harderhat.contractors.models.Contractor;
import com.chiark.harderhat.contractors.models.exceptions.ContractorNotFoundException;
import com.chiark.harderhat.contractors.models.requests.CreateContractorRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/contractors")
class ContractorController {

  private final ContractorService contractorService;

  ContractorController(ContractorService contractorService) {
    this.contractorService = contractorService;
  }

  @GetMapping("")
  List<Contractor> getAll() {
    return contractorService.getAll();
  }

  @GetMapping("/{id}")
  Contractor getById(@PathVariable UUID id) {
    return contractorService.getById(id)
        .orElseThrow(() -> new ContractorNotFoundException(id));
  }

  @PostMapping("/creation")
  Contractor create(@RequestBody CreateContractorRequest request) {
    return contractorService.create(request);
  }
}
