package com.supermarketmaster.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

//  销售查询参数

@Data
public class SaleQueryDTO {
    private String orderNo;
    private String customerName;
    private String customerPhone;
    private String payMethod;
    private Integer status;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    private Integer operatorId;
    private String orderBy = "create_time";
    private Boolean asc = false;
}
