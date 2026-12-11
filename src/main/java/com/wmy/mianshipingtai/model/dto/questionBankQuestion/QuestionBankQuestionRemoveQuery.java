package com.wmy.mianshipingtai.model.dto.questionBankQuestion;

import lombok.Data;

import java.io.Serializable;

@Data
public class QuestionBankQuestionRemoveQuery implements Serializable {

    private Long questionBankId;

    private Long questionId;

    private static final long serialVersionUID = 1L;
}
