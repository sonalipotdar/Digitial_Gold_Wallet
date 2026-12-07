package com.digitalgoldvault.DTO;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VendorBranchDetailResponse {

    private VendorBranchResponse vendorBranch;

    private List<TransactionHistoryResponse> transactionHistory;
}