import type { RouteRecordStringComponent } from '@vben/types';
import { useUserStore } from '@vben/stores';

import { useAuthStore } from '#/store';
import { SCHEDULE_ROUTES } from '#/utils/schedule';
import type { UserMenuItem } from './user';

export type { UserMenuItem };

/**
 * 将平铺的菜单列表转为 RouteRecordStringComponent[] 路由树
 * @param menuList 菜单列表
 * @param rootParentId 根节点的 parentId，默认 '0'
 */
export function transformMenuToRoutes(
  menuList: UserMenuItem[],
  rootParentId = '0',
): RouteRecordStringComponent[] {
  if (!menuList || menuList.length === 0) {
    return [];
  }

  const routeMap = new Map<string, any>();

  menuList.forEach((item) => {
    const hasChildren = menuList.some((child) => child.parentId === item.menuId);
    const isRoot = item.parentId === rootParentId;

    // 清理访问路径：叶子节点若以 /index 结尾，则截断为规范访问路径
    const cleanPath = item.menuUrl ? item.menuUrl.replace(/\/index$/, '') : '';

    const routeNode: any = {
      id: item.menuId,
      parentId: item.parentId,
      name: item.menuId,
      path: cleanPath || item.menuUrl,
      meta: {
        title: item.menuName,
        icon: item.menuIcon,
        order: item.orderNum,
        keepAlive: true,
        hideInMenu: false,
      },
    };

    if (hasChildren) {
      // 目录或顶级布局节点
      if (isRoot) {
        routeNode.component = 'BasicLayout';
      }
    } else {
      // 页面组件节点：component 对应 view 视图文件路径
      routeNode.component = item.menuUrl;
    }

    // 特殊页面配置
    if (item.menuId === 'system_dashboard_analytics') {
      routeNode.meta.affixTab = true;
    }
    if (
      cleanPath === SCHEDULE_ROUTES.instances ||
      cleanPath === SCHEDULE_ROUTES.logs
    ) {
      routeNode.meta.fullPathKey = false;
    }

    routeMap.set(item.menuId, routeNode);
  });

  // 构建树形层级结构
  const tree: RouteRecordStringComponent[] = [];

  menuList.forEach((item) => {
    const node = routeMap.get(item.menuId);
    if (!node) return;

    if (item.parentId === rootParentId) {
      tree.push(node);
    } else {
      const parent = routeMap.get(item.parentId);
      if (parent) {
        if (!parent.children) {
          parent.children = [];
        }
        parent.children.push(node);
      }
    }
  });

  // 按 orderNum 升序排序，并为有子节点的目录自动设置 redirect 到第一个子节点
  const sortAndSetRedirect = (nodes: any[]) => {
    nodes.sort((a, b) => (a.meta?.order ?? 0) - (b.meta?.order ?? 0));
    nodes.forEach((n) => {
      if (n.children && n.children.length > 0) {
        sortAndSetRedirect(n.children);
        if (!n.redirect && n.children[0]?.path) {
          n.redirect = n.children[0].path;
        }
      }
    });
  };

  sortAndSetRedirect(tree);

  return tree;
}

/**
 * 获取所有动态路由菜单
 * 优先从 userStore 中已缓存的 userInfo.menu 读取，避免多余的网络请求
 */
export async function getAllMenusApi(): Promise<RouteRecordStringComponent[]> {
  const userStore = useUserStore();
  const authStore = useAuthStore();

  let menuList: UserMenuItem[] = userStore.userInfo?.menu ?? [];

  // 如果 Store 中尚未缓存菜单，则拉取一次用户信息
  if (!menuList || menuList.length === 0) {
    const userInfo = await authStore.fetchUserInfo();
    menuList = userInfo?.menu ?? [];
  }

  return transformMenuToRoutes(menuList);
}

