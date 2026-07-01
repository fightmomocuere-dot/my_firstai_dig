package com.example.mapper;
import com.example.entity.ChatRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ChatRecordMapper {
    @Insert("insert into chat_record(user_id,role,content) values(#{userId},#{role},#{content})")
    int insert(ChatRecord record);

    @Select("select * from chat_record where user_id = #{userId} order by create_time asc")
    List<ChatRecord> selectByUserId(@Param("userId") Integer userId);

    @Delete("delete from chat_record where user_id = #{userId}")
    int deleteByUserId(@Param("userId") Integer userId);
}