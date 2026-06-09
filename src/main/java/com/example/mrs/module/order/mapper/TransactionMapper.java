package com.example.mrs.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mrs.module.order.entity.Transaction;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TransactionMapper extends BaseMapper<Transaction> {
}
