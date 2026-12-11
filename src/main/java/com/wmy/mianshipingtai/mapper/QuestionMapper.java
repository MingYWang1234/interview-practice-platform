package com.wmy.mianshipingtai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wmy.mianshipingtai.model.entity.Question;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
* @author MingYWang1234
* @description 针对表【question(题目)】的数据库操作Mapper
* @createDate 2026-10-24 17:12:18
* @Entity com.wmy.mianshipingtai.model.entity.Question
*/
public interface QuestionMapper extends BaseMapper<Question> {


    @Select("select * from question where updateTime >=#{minUpdateTime}")
    List<Question> listQuestionWithDelete(Date minUpdateTime);

}