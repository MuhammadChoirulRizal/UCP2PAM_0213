const { db } = require('../models');
const { Op } = require('sequelize');

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(payload, { transaction: t });
      
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  /**
   * Mengambil seluruh data hewan.
   * Mendukung pencarian nama/jenis lewat query `search` dan filter `status`.
   *
   * Contoh: GET /api/v1/hewan?search=sapi&status=tersedia
   */
  static async getAll({ search, status } = {}) {
    const where = {};

    const keyword = typeof search === 'string' ? search.trim() : '';
    if (keyword) {
      where[Op.or] = [
        { nama: { [Op.like]: `%${keyword}%` } },
        { jenis: { [Op.like]: `%${keyword}%` } },
      ];
    }

    if (status === 'tersedia' || status === 'terjual') {
      where.status = status;
    }

    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) throw new Error('Hewan tidak ditemukan');
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t); 
      
      const updatedHewan = await hewan.update(payload, { transaction: t });
      
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;