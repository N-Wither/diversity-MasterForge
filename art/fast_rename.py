from pathlib import Path

numberToNameMap = {
    '01': '*_gem_block',
    '02': '*_block',
    '03': '*_gem',
    '04': '*',
    '05': 'raw_*_block',
    '06': '*_axe',
    '07': '*_boots',
    '08': '*_chestplate',
    '09': '*_clump',
    '10': '*_cluster_shard',
    '11': '*_crushed_ore',
    '12': '*_crystal',
    '13': '*_dirty_dust',
    '14': '*_dust',
    '15': '*_fragment',
    '16': '*_gear',
    '17': '*_gravel',
    '18': '*_helmet',
    '19': '*_hoe',
    '20': '*_ingot',
    '21': '*_leggings',
    '22': '*_nugget',
    '23': '*_pickaxe',
    '24': '*_plate',
    '25': 'raw_*',
    '26': '*_rod',
    '27': '*_shard',
    '28': '*_shovel',
    '29': '*_sword'
}

def main():
    material_name = input('Material name: ').strip()
    if not material_name or any(char in material_name for char in '<>:"/\\|?*'):
        raise SystemExit('Enter a valid material name.')

    output = Path(__file__).resolve().parent / 'output'
    for number, template in numberToNameMap.items():
        source = output / f'frame_{number}.png'
        if not template or not source.is_file():
            continue

        target = output / (template.replace('*', material_name) + '.png')
        if target.exists() or target.is_symlink():
            print(f'Skipped {source.name} because {target.name} already exists.')
            continue
        source.rename(target)


if __name__ == '__main__':
    main()
