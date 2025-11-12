// 图片路径处理工具

/**
 * 处理图片路径，为相对路径添加基础路径
 * @param {string} path - 数据库中存储的图片相对路径
 * @returns {string} 完整的图片路径
 */
export function getImagePath(path) {
  // 如果路径为空或已经是完整路径，直接返回
  if (!path || path.startsWith('http')) {
    return path;
  }
  
  // 如果是相对路径，添加API基础路径
  if (path.startsWith('/')) {
    return '/api/static/images' + path;
  }
  
  return '/api/static/images/' + path;
}

/**
 * 处理用户头像路径
 * @param {string} avatarPath - 头像相对路径
 * @returns {string} 完整的头像路径
 */
export function getAvatarPath(avatarPath) {
  return getImagePath(avatarPath);
}

/**
 * 处理图书封面图片路径
 * @param {string} coverImagePath - 封面图片相对路径
 * @returns {string} 完整的封面图片路径
 */
export function getBookCoverPath(coverImagePath) {
  return getImagePath(coverImagePath);
}