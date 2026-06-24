package com.rewardsystem.mappers;

import com.rewardsystem.dto.VirtualAccountResponse;
import com.rewardsystem.entity.VirtualAccount;
import org.springframework.stereotype.Service;

@Service
public class AccountMapper {

    public VirtualAccountResponse fromAccount(VirtualAccount account) {
        return new VirtualAccountResponse(
                account.getId(),
                account.getUserId(),
                account.getCurrentBalance(),
                account.getCreatedAt(),
                account.getUpdateAt()

        );
    }
}
