package com.wmy.mianshipingtai.model.dto.question;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 批量删除题目请求
 *
 */
@Data
public class QuestionBatchDeleteRequest implements Serializable {

    private List<Long> quyestionIdList;

    private static final long serialVersionUID = 1L;
}