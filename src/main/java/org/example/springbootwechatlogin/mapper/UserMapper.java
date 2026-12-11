package org.example.springbootwechatlogin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.example.springbootwechatlogin.entity.User;

/**
 * 用户数据访问层接口（Mapper）
 * 
 * <p>该接口继承了MyBatis-Plus的BaseMapper，自动获得了丰富的基础CRUD操作方法，
 * 无需编写SQL语句即可完成常见的数据库操作。</p>
 * 
 * <p>BaseMapper提供的主要方法包括：</p>
 * <ul>
 *   <li>insert(T entity) - 插入一条记录</li>
 *   <li>deleteById(Serializable id) - 根据ID删除</li>
 *   <li>updateById(T entity) - 根据ID更新</li>
 *   <li>selectById(Serializable id) - 根据ID查询</li>
 *   <li>selectOne(Wrapper<T> queryWrapper) - 查询一条记录</li>
 *   <li>selectList(Wrapper<T> queryWrapper) - 查询列表</li>
 *   <li>selectPage(IPage<T> page, Wrapper<T> queryWrapper) - 分页查询</li>
 * </ul>
 * 
 * <p>如需复杂查询，可以在此接口中添加自定义方法，并在对应的XML文件中编写SQL语句，
 * 或者使用MyBatis-Plus的注解方式编写简单查询。</p>
 * 
 * <p>使用示例：</p>
 * <pre>
 * // 根据openid查询用户
 * QueryWrapper&lt;User&gt; wrapper = new QueryWrapper&lt;&gt;();
 * wrapper.eq("openid", "wx_openid_123");
 * User user = userMapper.selectOne(wrapper);
 * </pre>
 *
 * @author SpringBootWechatLogin
 * @version 1.0.0
 * @since 2024-01-01
 * @see com.baomidou.mybatisplus.core.mapper.BaseMapper
 * @see org.example.springbootwechatlogin.entity.User
 */
@Mapper // MyBatis注解：标记这是一个Mapper接口，Spring Boot会自动扫描并注册为Bean
public interface UserMapper extends BaseMapper<User> {
    
    // 继承BaseMapper后，无需定义基础的CRUD方法，已自动获得以下功能：
    // - 根据ID进行增删改查
    // - 根据条件进行查询、更新、删除
    // - 分页查询
    // - 批量操作等
    
    // 如果需要复杂的自定义查询，可以在这里添加方法声明
    // 例如：
    // List<User> findUsersByNicknameLike(@Param("nickname") String nickname);
    // int countActiveUsers();
    // UserMapper.java
    @Update("UPDATE users SET avatar_url = #{avatarUrl}, nickname = #{nickname} WHERE openid = #{openid}")
    int updateAvatarByOpenid(@Param("openid") String openid,
                             @Param("avatarUrl") String avatarUrl,
                             @Param("nickname") String nickname);
}
