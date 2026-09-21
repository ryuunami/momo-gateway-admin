/**
 * 路由操作返回消息模型 (对应后端 MessageModel)
 */
export interface RouteMessageItem {
  /** 消息内容 */
  message: string;
}

/**
 * 路由消息返回结构 (对应后端 ResultObj<MessageModel>)
 */
export type RouteMessageContent = {
  content: string | RouteMessageItem;
  meta?: any;
};
