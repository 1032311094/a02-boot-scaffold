package com.a02.boot.framework.common.utils;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 树结构工具类。
 */
public final class TreeUtils {

    private TreeUtils() {
    }

    /**
     * 将平铺列表构建为树结构。
     * <p>
     * 根节点判定规则：
     * <br>1. parentId 为 null；
     * <br>2. parentId 未找到对应父节点；
     * <br>3. parentId 与当前节点 id 相同（自引用）。
     * </p>
     *
     * @param nodes          平铺节点列表
     * @param idGetter       节点 id 获取函数
     * @param parentIdGetter 节点 parentId 获取函数
     * @param childrenSetter 节点 children 赋值函数
     * @return 树结构根节点列表
     */
    public static <T, K> List<T> buildTree(
            Collection<T> nodes,
            Function<T, K> idGetter,
            Function<T, K> parentIdGetter,
            BiConsumer<T, List<T>> childrenSetter
    ) {
        return buildTree(nodes, idGetter, parentIdGetter, childrenSetter, null);
    }

    /**
     * 将平铺列表构建为树结构，并指定根节点 parentId。
     *
     * @param nodes          平铺节点列表
     * @param idGetter       节点 id 获取函数
     * @param parentIdGetter 节点 parentId 获取函数
     * @param childrenSetter 节点 children 赋值函数
     * @param rootParentId   根节点 parentId 标识（例如 0L）；传 null 表示不指定
     * @return 树结构根节点列表
     */
    public static <T, K> List<T> buildTree(
            Collection<T> nodes,
            Function<T, K> idGetter,
            Function<T, K> parentIdGetter,
            BiConsumer<T, List<T>> childrenSetter,
            K rootParentId
    ) {
        Objects.requireNonNull(idGetter, "idGetter");
        Objects.requireNonNull(parentIdGetter, "parentIdGetter");
        Objects.requireNonNull(childrenSetter, "childrenSetter");

        if (nodes == null || nodes.isEmpty()) {
            return Collections.emptyList();
        }

        List<T> nodeList = new ArrayList<>(nodes);
        Map<K, T> idToNodeMap = new LinkedHashMap<>(nodeList.size() * 2);
        Map<T, List<T>> childrenMap = new IdentityHashMap<>(nodeList.size());

        // 将列表转为Map，key为ID，值为对象。并且初始化对象的子节点
        for (T node : nodeList) {
            K id = idGetter.apply(node);
            if (id == null) {
                throw new IllegalArgumentException("node id can not be null: " + node);
            }
            if (idToNodeMap.containsKey(id)) {
                throw new IllegalArgumentException("duplicate node id: " + id);
            }
            idToNodeMap.put(id, node);

            List<T> children = new ArrayList<>();
            childrenMap.put(node, children);
            childrenSetter.accept(node, children);
        }

        List<T> roots = new ArrayList<>();
        for (T node : nodeList) {
            // 获取节点ID
            K id = idGetter.apply(node);
            // 获取parent ID
            K parentId = parentIdGetter.apply(node);

            if (Objects.equals(parentId, rootParentId)) {
                roots.add(node);
            } else if (rootParentId == null && !idToNodeMap.containsKey(parentId)) {
                roots.add(node);
            } else {
                T parent = idToNodeMap.get(parentId);
                if (parent != null) {
                    childrenMap.get(parent).add(node);
                }
            }
        }

        return roots;
    }
}
