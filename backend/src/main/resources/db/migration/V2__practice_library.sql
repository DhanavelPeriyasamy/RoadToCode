INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('pair-sum','Pair Sum','Easy',ARRAY['Arrays','Hashing'],'Given an array of integers and a target, return two distinct zero-based indices whose values sum to the target. Output indices in ascending order. Exactly one valid pair exists.',ARRAY['2 ≤ n ≤ 10,000','-10⁹ ≤ values and target ≤ 10⁹']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'4
2 7 11 15
9','0 1','2 + 7 = 9.',false FROM problems WHERE slug='pair-sum';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'3
3 2 4
6','1 2','',false FROM problems WHERE slug='pair-sum';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('mirror-word','Mirror Word','Easy',ARRAY['Strings','Two Pointers'],'Determine whether a lowercase word reads the same forwards and backwards. Print true or false.',ARRAY['1 ≤ length ≤ 100,000','Only lowercase English letters']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'level','true','',false FROM problems WHERE slug='mirror-word';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'code','false','',false FROM problems WHERE slug='mirror-word';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('balanced-brackets','Balanced Brackets','Easy',ARRAY['Stack','Strings'],'Given a string containing parentheses, square brackets and braces, determine whether every opening bracket is closed in the correct order. Print true or false.',ARRAY['1 ≤ length ≤ 100,000']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'([])','true','',false FROM problems WHERE slug='balanced-brackets';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'([)]','false','',false FROM problems WHERE slug='balanced-brackets';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('maximum-streak','Maximum Streak','Medium',ARRAY['Arrays','Dynamic Programming'],'Read n and n integers. Find the maximum sum of a non-empty contiguous subarray.',ARRAY['1 ≤ n ≤ 100,000','-10⁴ ≤ each value ≤ 10⁴']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'5
-2 3 4 -1 2','8','',false FROM problems WHERE slug='maximum-streak';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'3
-4 -2 -8','-2','',false FROM problems WHERE slug='maximum-streak';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('prime-check','Prime Check','Easy',ARRAY['Mathematics'],'Given an integer n, print true if n is prime and false otherwise.',ARRAY['1 ≤ n ≤ 10⁹']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'29','true','',false FROM problems WHERE slug='prime-check';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'1','false','',false FROM problems WHERE slug='prime-check';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('longest-unique-window','Longest Unique Window','Medium',ARRAY['Strings','Sliding Window'],'Read a word and find the length of the longest contiguous substring with no repeated characters.',ARRAY['1 ≤ length ≤ 100,000']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'abcaef','5','',false FROM problems WHERE slug='longest-unique-window';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'aaaa','1','',false FROM problems WHERE slug='longest-unique-window';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('grid-paths','Grid Paths','Medium',ARRAY['Dynamic Programming'],'Read m and n. Count paths from the top-left to the bottom-right of an m × n grid using only right and down moves. Return the count modulo 1,000,000,007.',ARRAY['1 ≤ m,n ≤ 500']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'3 3','6','',false FROM problems WHERE slug='grid-paths';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'1 4','1','',false FROM problems WHERE slug='grid-paths';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('merge-routes','Merge Routes','Medium',ARRAY['Sorting','Arrays'],'Read n closed intervals. Merge overlapping intervals and output the resulting intervals sorted by their start, one per line.',ARRAY['1 ≤ n ≤ 100,000','start ≤ end']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'3
1 4
3 6
8 9','1 6
8 9','',false FROM problems WHERE slug='merge-routes';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'2
1 2
2 3','1 3','',false FROM problems WHERE slug='merge-routes';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('shortest-road','Shortest Road','Hard',ARRAY['Graphs','Heap'],'Read n and m followed by m directed edges u v w. Find the shortest distance from vertex 1 to vertex n, or -1 if no path exists.',ARRAY['1 ≤ n ≤ 100,000','0 ≤ m ≤ 200,000','Non-negative weights']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'3 3
1 2 4
2 3 2
1 3 9','6','',false FROM problems WHERE slug='shortest-road';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'2 0','-1','',false FROM problems WHERE slug='shortest-road';
INSERT INTO problems(slug,title,difficulty,tags,description,constraints) VALUES ('minimum-edit-route','Minimum Edit Route','Hard',ARRAY['Strings','Dynamic Programming'],'Read two words and find the minimum number of insertions, deletions and substitutions to transform one into the other.',ARRAY['1 ≤ each length ≤ 1,000']);
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'road
code','3','',false FROM problems WHERE slug='minimum-edit-route';
INSERT INTO test_cases(problem_id,input,expected_output,explanation,hidden) SELECT id,'abc
abc','0','',false FROM problems WHERE slug='minimum-edit-route';
