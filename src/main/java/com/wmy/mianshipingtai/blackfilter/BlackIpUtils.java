package com.wmy.mianshipingtai.blackfilter;

import cn.hutool.bloomfilter.BitMapBloomFilter;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.csp.sentinel.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.yaml.snakeyaml.Yaml;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//黑名单过滤工具类
@Slf4j
public class BlackIpUtils {

    // 预期 10 万个 IP、误判率 1% 对应的位数组长度
    private static final int BLOOM_FILTER_SIZE = 958506;

    /**
     * 布隆过滤器：整体替换，不原地修改。
     * volatile 保证替换引用后其他线程立即可见
     */
    private static volatile BitMapBloomFilter bloomFilter;

    /**
     * 精确黑名单：布隆过滤器说"存在"时用它复核，避免误判拦截正常用户
     */
    private static volatile Set<String> blackIpSet = Collections.emptySet();

    //判断IP是否在黑名单
    public static boolean isBlackIp(String ip) {
        if (ip == null || bloomFilter == null) {
            return false;
        }
        // 第一层：布隆过滤器说不存在，一定不存在，直接放行
        if (!bloomFilter.contains(ip)) {
            return false;
        }
        // 第二层：布隆过滤器说存在，可能是误判，用精确集合复核
        return blackIpSet.contains(ip);
    }

    //创建IP黑名单
    public static void rebuildBlackIp(String configInfo){
        if(StringUtil.isBlank(configInfo)){
            configInfo = "{}";
        }
        //解析yaml文件
        Yaml yaml = new Yaml();
        Map map = yaml.loadAs(configInfo, Map.class);
        List<String> blackList =(List<String>)map.get("blackIp");
        // 先在局部完整构建新快照，最后一步才替换引用
        BitMapBloomFilter newFilter;
        Set<String> newSet;
        if(CollUtil.isNotEmpty(blackList)){
            newFilter = new BitMapBloomFilter(BLOOM_FILTER_SIZE);
            for(String ip : blackList){
                newFilter.add(ip);
            }
            newSet = Collections.unmodifiableSet(new HashSet<>(blackList));
        }else{
            newFilter = new BitMapBloomFilter(100);
            newSet = Collections.emptySet();
        }
        blackIpSet = newSet;
        bloomFilter = newFilter;
        log.info("black ip list rebuilt, size = {}", newSet.size());
    }

}
