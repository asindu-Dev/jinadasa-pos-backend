package com.asindu.jinadasa_pos.exception;

/** Returns 422 and not 401, because a 401 would sign the cashier out. */
public class OwnerApprovalFailedException extends BusinessRuleException {
    public OwnerApprovalFailedException(String message) {
        super("OWNER_APPROVAL_FAILED", message);
    }
}
