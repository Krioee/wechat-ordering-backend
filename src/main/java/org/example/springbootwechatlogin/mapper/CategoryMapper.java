package org.example.springbootwechatlogin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.springbootwechatlogin.entity.Category;
import org.springframework.stereotype.Repository;

/**
 * 菜品分类Mapper接口，用于操作category表
 * 继承BaseMapper后，自带selectList/selectById/insert/update/delete等基础方法
 */
@Repository // 让Spring识别Mapper接口（避免IDE报错）
public interface CategoryMapper extends BaseMapper<Category> {
}
