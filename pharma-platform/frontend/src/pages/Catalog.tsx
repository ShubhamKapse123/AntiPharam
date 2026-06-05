import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { catalogService } from '../api/catalogService';
import { Pill, Search, Plus } from 'lucide-react';
import styles from './Catalog.module.scss';

const Catalog = () => {
  const { data, isLoading } = useQuery({
    queryKey: ['drugs', 0, 20],
    queryFn: () => catalogService.getDrugs(0, 20)
  });

  return (
    <div className="animate-fade-in">
      <div className={styles.header}>
        <div>
          <h1 className="text-gradient">Drug Catalog</h1>
          <p>Manage pharmaceutical inventory and pricing.</p>
        </div>
        <button className={styles.addBtn}>
          <Plus size={18} /> Add Drug
        </button>
      </div>

      <div className={`glass-panel ${styles.catalogContainer}`}>
        <div className={styles.toolbar}>
          <div className={styles.searchBar}>
            <Search size={18} />
            <input type="text" placeholder="Search drugs by name or code..." />
          </div>
        </div>

        {isLoading ? (
          <div className="text-center text-muted" style={{ padding: '3rem' }}>Loading catalog...</div>
        ) : (
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Code</th>
                <th>Name</th>
                <th>Category</th>
                <th>Price</th>
                <th>Status</th>
                <th>Prescription</th>
              </tr>
            </thead>
            <tbody>
              {data?.content.map(drug => (
                <tr key={drug.id}>
                  <td className={styles.codeCell}><Pill size={14} /> {drug.drugCode}</td>
                  <td className={styles.nameCell}>{drug.name}</td>
                  <td>{drug.category}</td>
                  <td className={styles.priceCell}>${drug.unitPrice}</td>
                  <td>
                    <span className={`${styles.badge} ${styles['badge-' + drug.status.toLowerCase()]}`}>
                      {drug.status}
                    </span>
                  </td>
                  <td>{drug.requiresPrescription ? 'Yes' : 'No'}</td>
                </tr>
              ))}
              {(!data || data.content.length === 0) && (
                <tr>
                  <td colSpan={6} className="text-center text-muted" style={{ padding: '2rem' }}>No drugs found in catalog.</td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default Catalog;
